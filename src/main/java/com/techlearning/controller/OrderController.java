package com.techlearning.controller;

import com.fasterxml.jackson.annotation.JsonView;
import com.techlearning.domains.Order;
import com.techlearning.repository.OrderRepository;
import com.techlearning.view.Views;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository repository;

    public OrderController(OrderRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/allOrders")
    public List<Order> findAll() {
        return repository.findAll();
    }

    public record OrderResponse(
            Long id,
            String description
    ) { }

    @GetMapping("/orders/{id}")
    public OrderResponse findOrder(@PathVariable Long id) {
        Optional<Order> order =  repository.findById(id);
        return order.map(o -> new OrderResponse(o.getId(), o.getDescription()))
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @GetMapping("/public/orders/{id}")
    @JsonView(value = {Views.OrderView.Public.class})
    public Order findOrderJson(@PathVariable Long id) {
        Optional<Order> order =  repository.findById(id);
        return order.orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @GetMapping("/default/orders/{id}")
    @JsonView(value = {Views.OrderView.Default.class})
    public Order findOrderDefaultJson(@PathVariable Long id) {
        Optional<Order> order =  repository.findById(id);
        return order.orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }

    @PostMapping("/createOrder")
    public ResponseEntity<Order> create(@RequestBody Order order) {
        return new ResponseEntity<>(repository.save(order), org.springframework.http.HttpStatus.CREATED);
    }
}