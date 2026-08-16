package com.samirsahoo.fifteenfactor.orders.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.samirsahoo.fifteenfactor.orders.config.SecurityConfig;
import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = OrderController.class)
@Import(SecurityConfig.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockBean
    private OrderService orderService;

    @Test
    void createOrderRequiresWriteScope() throws Exception {
        Order order = new Order("WIDGET-1", 2, 1000L, "USD");
        when(orderService.createOrder(anyString(), anyInt(), anyString())).thenReturn(order);

        mockMvc.perform(post("/orders")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "orders.write")))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new OrderRequest("WIDGET-1", 2, "USD"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("WIDGET-1"))
                .andExpect(jsonPath("$.totalCents").value(2000));
    }

    @Test
    void createOrderRejectsReadOnlyScope() throws Exception {
        mockMvc.perform(post("/orders")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "orders.read")))
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(new OrderRequest("WIDGET-1", 2, "USD"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getOrderRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/orders/some-id"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOrderReturnsOrderWithReadScope() throws Exception {
        Order order = new Order("WIDGET-1", 1, 500L, "USD");
        when(orderService.getOrder(order.getId())).thenReturn(order);

        mockMvc.perform(get("/orders/" + order.getId())
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "orders.read"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));
    }
}
