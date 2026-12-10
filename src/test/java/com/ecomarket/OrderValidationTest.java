package com.ecomarket;

import com.ecomarket.controller.OrderController;
import com.ecomarket.exception.GlobalExceptionHandler;
import com.ecomarket.service.OrderService;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Igual que ProductValidationTest, pero para los cuerpos de pedidos y pagos.
class OrderValidationTest {
    private OrderService service;
    private MockMvc mvc;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void prepare() {
        service = mock(OrderService.class);
        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new OrderController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
    }

    @AfterEach
    void closeValidator() { validator.close(); }

    private String order(String items) {
        return "{\"customerName\":\"Ana\",\"customerEmail\":\"ana@example.com\",\"customerPhone\":\"300\","
                + "\"shippingAddress\":\"Calle 10\",\"items\":" + items + "}";
    }

    @Test
    void rejectsMissingCustomerDataAndEmptyItems() throws Exception {
        mvc.perform(post("/api/orders").contentType("application/json")
                .content("{\"customerName\":\" \",\"items\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.customerName", hasItem("El nombre es obligatorio")))
            .andExpect(jsonPath("$.errors.customerEmail").exists())
            .andExpect(jsonPath("$.errors.customerPhone").exists())
            .andExpect(jsonPath("$.errors.shippingAddress").exists())
            .andExpect(jsonPath("$.errors.items").exists());
        verifyNoInteractions(service);
    }

    @Test
    void validatesEachItemOfTheList() throws Exception {
        // @Valid sobre la lista revisa cada línea: cantidad 1-99 y producto obligatorio.
        for (String items : new String[]{"[{\"productId\":1,\"quantity\":0}]",
                "[{\"productId\":1,\"quantity\":100}]", "[{\"quantity\":1}]"}) {
            mvc.perform(post("/api/orders").contentType("application/json").content(order(items)))
                .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }

    @Test
    void paymentAndStatusRequireAValue() throws Exception {
        mvc.perform(post("/api/orders/1/payment").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.method").exists());
        mvc.perform(put("/api/orders/1/status").contentType("application/json").content("{\"status\":\" \"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.status").exists());
        verifyNoInteractions(service);
    }
}
