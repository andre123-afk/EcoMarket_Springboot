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

// Filtros reales, login real, roles reales y CORS real; servicios simulados, sin MySQL.
@SpringJUnitConfig(SecurityFlowTest.Config.class)
@WebAppConfiguration
@TestPropertySource(properties = {
        "ecomarket.auth.admin.username=admin-test",
        "ecomarket.auth.admin.password=admin-password-only",
        "ecomarket.auth.customer.username=customer-test",
        "ecomarket.auth.customer.password=customer-password-only",
        "ecomarket.jwt.secret=secret-key-ecomarket-spring-boot-s08",
        "ecomarket.jwt.issuer=ecomarket-test",
        "ecomarket.jwt.ttl-seconds=900",
        "ecomarket.cors.origin=http://127.0.0.1:5500"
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

    String login(String username, String password) throws Exception {
        var response = mvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse();
        return mapper.readTree(response.getContentAsString()).get("accessToken").asText();
    }

    String loginAdmin() throws Exception {
        return login("admin-test", "admin-password-only");
    }

    String loginCustomer() throws Exception {
        return login("customer-test", "customer-password-only");
    }

    String signed(String issuer, Instant expires) {
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .issuer(issuer)
                        .subject("admin-test")
                        .claim("roles", List.of("ADMIN"))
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
    void visitorReceives401OnAdminEndpointsBeforeCallingServices() throws Exception {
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
    void customerReceives403OnAdminEndpointsButCanReadMe() throws Exception {
        String customerToken = loginCustomer();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("customer-test"))
                .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"));

        for (String resource : List.of("products", "categories")) {
            mvc.perform(post("/api/" + resource)
                            .header("Authorization", "Bearer " + customerToken)
                            .contentType("application/json")
                            .content("{}"))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
            mvc.perform(put("/api/" + resource + "/1")
                            .header("Authorization", "Bearer " + customerToken)
                            .contentType("application/json")
                            .content("{}"))
                    .andExpect(status().isForbidden());
            mvc.perform(delete("/api/" + resource + "/1")
                            .header("Authorization", "Bearer " + customerToken))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/orders").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/orders/1/status")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/messages").header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
        verifyNoInteractions(products, categories, orders, messages);
    }

    @Test
    void adminLoginAndMeIncludeAdminRole() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + loginAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin-test"))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));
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
        String token = loginAdmin();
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
    void adminInputStillValidated() throws Exception {
        mvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + loginAdmin())
                        .contentType("application/json")
                        .content("{\"name\":\"\",\"price\":-1,\"stock\":0,\"available\":true,\"categoryId\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.categoryId").isArray());
        verifyNoInteractions(products);
    }

    @Test
    void adminDeleteReachesServiceAndPreservesConflict() throws Exception {
        doThrow(new BusinessConflictException("Desactiva primero")).when(products).delete(1L);
        mvc.perform(delete("/api/products/1").header("Authorization", "Bearer " + loginAdmin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Desactiva primero"));
        verify(products).delete(1L);
    }

    @Test
    void corsPreflightAllowsConfiguredOriginAndRejectsOthers() throws Exception {
        mvc.perform(options("/api/products")
                        .header("Origin", "http://127.0.0.1:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"))
                .andExpect(header().string("Access-Control-Expose-Headers", "Location"));

        mvc.perform(options("/api/products")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
