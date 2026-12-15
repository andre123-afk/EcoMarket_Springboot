package com.ecomarket;

import com.ecomarket.controller.CustomerController;
import com.ecomarket.exception.GlobalExceptionHandler;
import com.ecomarket.service.CustomerService;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// MockMvc con el validador real: verifica @Valid de clientes sin MySQL.
class CustomerValidationTest {
    private CustomerService service;
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void prepare() {
        service = mock(CustomerService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new CustomerController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @AfterEach
    void closeValidator() { validator.close(); }

    @Test
    void rejectsInvalidDataBeforeCallingService() throws Exception {
        String[] bodies = {
                "{\"name\":\"\",\"email\":\"ana@example.com\"}",
                "{\"name\":\"Ana\",\"email\":\"\"}",
                "{\"name\":\"Ana\",\"email\":\"no-es-correo\"}",
                "{\"name\":\"Ana\",\"email\":\"ana@example.com\",\"phone\":\"" + "1".repeat(31) + "\"}"
        };
        for (String body : bodies) {
            mvc.perform(post("/api/customers").contentType("application/json").content(body))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }
}
