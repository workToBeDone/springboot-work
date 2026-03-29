package com.techlearning.controller;

import com.techlearning.domains.Order;
import com.techlearning.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderRepository mockRepository;

    @Test
    void testFindAll() throws Exception {
        // Setup
        // Configure OrderRepository.findAll(...).
        final Order order = new Order();
        order.setId(0L);
        order.setDescription("description");
        final List<Order> orders = List.of(order);
        when(mockRepository.findAll()).thenReturn(orders);

        // Run the test and verify the results
        mockMvc.perform(get("/orders/allOrders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
                //.andExpect(content().json("{}", true));
    }

    @Test
    void testFindAll_OrderRepositoryReturnsNoItems() throws Exception {
        // Setup
        when(mockRepository.findAll()).thenReturn(Collections.emptyList());

        // Run the test and verify the results
        mockMvc.perform(get("/orders/allOrders")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]", true));
    }

    /*@Test
    void testCreate() throws Exception {
        // Setup
        // Configure OrderRepository.save(...).
        final Order order = new Order();
        order.setId(0L);
        order.setDescription("description");
        when(mockRepository.save(any(Order.class))).thenReturn(order);

        // Run the test and verify the results
        mockMvc.perform(post("/orders/createOrder")
                        .content("content").contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("{}", true));
    }*/
}
