package com.order.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.system.constants.OrderStatus;
import com.order.system.entities.Order;
import com.order.system.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);
    }

    @Test
    void placeOrder_shouldReturnCreatedOrder() throws Exception {
        when(orderService.createOrder(any(Order.class))).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()))
                .andExpect(jsonPath("$.status").value(order.getStatus().toString()));
    }

    @Test
    void getOrder_shouldReturnOrderWhenFound() throws Exception {
        when(orderService.getOrderDetails(1L)).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(order.getId()));
    }

    @Test
    void getOrder_shouldReturnNotFoundWhenOrderNotFound() throws Exception {
        when(orderService.getOrderDetails(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/{id}", 2L))
                .andExpect(status().isNotFound());
    }

    @Test
    void listOrders_shouldReturnListOfOrders() throws Exception {
        when(orderService.listOrders(null)).thenReturn(Arrays.asList(order));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(order.getId()));
    }

    @Test
    void listOrdersByStatus_shouldReturnFilteredListOfOrders() throws Exception {
        when(orderService.listOrders(OrderStatus.PENDING)).thenReturn(Collections.singletonList(order));

        mockMvc.perform(get("/api/orders")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value(OrderStatus.PENDING.toString()));
    }

    @Test
    void updateStatus_shouldReturnUpdatedOrderWhenSuccessful() throws Exception {
        Order updatedOrder = new Order();
        updatedOrder.setId(1L);
        updatedOrder.setStatus(OrderStatus.SHIPPED);
        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.SHIPPED))).thenReturn(updatedOrder);

        mockMvc.perform(put("/api/orders/{id}/status", 1L)
                        .param("status", "SHIPPED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(OrderStatus.SHIPPED.toString()));
    }

    @Test
    void updateStatus_shouldReturnNotFoundWhenOrderNotFound() throws Exception {
        when(orderService.updateOrderStatus(eq(99L), any(OrderStatus.class))).thenThrow(new RuntimeException("Order not found"));

        mockMvc.perform(put("/api/orders/{id}/status", 99L)
                        .param("status", "SHIPPED"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelOrder_shouldReturnOkWhenSuccessful() throws Exception {
        doNothing().when(orderService).cancelOrder(1L);

        mockMvc.perform(post("/api/orders/{id}/cancel", 1L))
                .andExpect(status().isOk());
    }

    @Test
    void cancelOrder_shouldReturnBadRequestWhenInvalidState() throws Exception {
        doThrow(new IllegalStateException("Order already shipped")).when(orderService).cancelOrder(1L);

        mockMvc.perform(post("/api/orders/{id}/cancel", 1L))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelOrder_shouldReturnNotFoundWhenOrderNotFound() throws Exception {
        doThrow(new RuntimeException("Order not found")).when(orderService).cancelOrder(99L);

        mockMvc.perform(post("/api/orders/{id}/cancel", 99L))
                .andExpect(status().isNotFound());
    }
}
