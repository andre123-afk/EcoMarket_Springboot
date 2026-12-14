package com.ecomarket;

import com.ecomarket.config.SecurityConfig;
import com.ecomarket.controller.*;
import com.ecomarket.exception.BusinessConflictException;
import com.ecomarket.exception.GlobalExceptionHandler;
import com.ecomarket.security.SecurityProblemHandlers;
import com.ecomarket.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Filtros reales, login real y firma real; servicios simulados, sin MySQL.
@SpringJUnitConfig(SecurityFlowTest.Config.class)
@WebAppConfiguration
@TestPropertySource(properties = {
        "ecomarket.auth.username=admin-test",
        "ecomarket.auth.password=test-password-only",
        "ecomarket.jwt.secret=secret-key-ecomarket-spring-boot-s08",
        "ecomarket.jwt.issuer=ecomarket-test",
        "ecomarket.jwt.ttl-seconds=900"
})
class SecurityFlowTest {
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({
            SecurityConfig.class,
            SecurityProblemHandlers.class,
            AuthController.class,
            AuthService.class,
            JwtService.class,
            ProductController.class,
            CategoryController.class,
            OrderController.class,
            ContactMessageController.class,
            GlobalExceptionHandler.class
    })
    static class Config {
        @Bean JsonMapper jsonMapper() { return JsonMapper.builder().build(); }
        @Bean ProductService productService() { return mock(ProductService.class); }
        @Bean CategoryService categoryService() { return mock(CategoryService.class); }
        @Bean OrderService orderService() { return mock(OrderService.class); }
        @Bean ContactMessageService contactMessageService() { return mock(ContactMessageService.class); }
    }

    @Autowired WebApplicationContext context;
    @Autowired FilterChainProxy filters;
    @Autowired ProductService products;
    @Autowired CategoryService categories;
    @Autowired OrderService orders;
    @Autowired ContactMessageService messages;
    @Autowired JwtEncoder encoder;

    MockMvc mvc;
    JsonMapper mapper = JsonMapper.builder().build();

    @BeforeEach
    void setup() {
        reset(products, categories, orders, messages);
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filters).build();
    }

    String login() throws Exception {
        var response = mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"admin-test\",\"password\":\"test-password-only\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse();
        return mapper.readTree(response.getContentAsString()).get("accessToken").asText();
    }

    String signed(String issuer, Instant expires) {
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer(issuer)
                        .subject("admin-test")
                        .issuedAt(Instant.now().minusSeconds(600))
                        .expiresAt(expires)
                        .build())).getTokenValue();
    }

    @Test
    void publicCatalogWorksWithoutToken() throws Exception {
        when(categories.findAll()).thenReturn(List.of());
        when(products.findProducts(null)).thenReturn(List.of());
        mvc.perform(get("/api/categories")).andExpect(status().isOk());
        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }

    @Test
    void adminEndpointsRequireTokenBeforeCallingServices() throws Exception {
        for (String resource : List.of("products", "categories")) {
            mvc.perform(post("/api/" + resource).contentType("application/json").content("{}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string("WWW-Authenticate", "Bearer"))
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
            mvc.perform(put("/api/" + resource + "/1").contentType("application/json").content("{}"))
                    .andExpect(status().isUnauthorized());
            mvc.perform(delete("/api/" + resource + "/1"))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/orders/1/status").contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/messages")).andExpect(status().isUnauthorized());
        verifyNoInteractions(products, categories, orders, messages);
    }

    @Test
    void loginAndMeUseAuthenticatedSubject() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + login()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin-test"));
    }

    @Test
    void badCredentialsHaveGeneric401Not500() throws Exception {
        for (String user : List.of("admin-test", "unknown")) {
            mvc.perform(post("/api/auth/login")
                            .contentType("application/json")
                            .content("{\"username\":\"" + user + "\",\"password\":\"wrong\"}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Usuario o contraseña incorrectos."));
        }
    }

    @Test
    void blankLoginGetsValidationErrors() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").isArray());
    }

    @Test
    void expiredAndWrongIssuerTokensFail() throws Exception {
        for (String token : List.of(
                signed("ecomarket-test", Instant.now().minusSeconds(60)),
                signed("another-issuer", Instant.now().plusSeconds(300)))) {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }
    }

    @Test
    void alteredSignatureFails() throws Exception {
        String token = login();
        int start = token.lastIndexOf('.') + 1;
        String altered = token.substring(0, start)
                + (token.charAt(start) == 'A' ? 'B' : 'A')
                + token.substring(start + 1);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + altered))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer malformed"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedInputStillValidated() throws Exception {
        mvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + login())
                        .contentType("application/json")
                        .content("{\"name\":\"\",\"price\":-1,\"stock\":0,\"available\":true,\"categoryId\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryId").isArray());
        verifyNoInteractions(products);
    }

    @Test
    void authenticatedDeleteReachesServiceAndPreservesConflict() throws Exception {
        doThrow(new BusinessConflictException("Desactiva primero")).when(products).delete(1L);
        mvc.perform(delete("/api/products/1").header("Authorization", "Bearer " + login()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Desactiva primero"));
        verify(products).delete(1L);
    }
}
