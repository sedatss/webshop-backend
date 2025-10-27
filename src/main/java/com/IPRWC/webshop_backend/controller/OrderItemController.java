package com.IPRWC.webshop_backend.controller;

import com.IPRWC.webshop_backend.model.OrderItem;
import com.IPRWC.webshop_backend.service.OrderItemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/order-items")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping
    public List<OrderItem> getAllOrderItems() {
        return orderItemService.getAllOrderItems();
    }

    @GetMapping("/{orderItemId}")
    public Optional<OrderItem> getOrderItemById(@PathVariable Long orderItemId) {
        return orderItemService.getOrderItemById(orderItemId);
    }

    @PostMapping
    public OrderItem createOrderItem(@RequestBody OrderItem orderItem) {
        return orderItemService.saveOrderItem(orderItem);
    }

    @PutMapping("/{orderItemId}")
    public OrderItem updateOrderItem(@PathVariable Long orderItemId, @RequestBody OrderItem orderItem) {
        OrderItem existingItem = orderItemService.getOrderItemById(orderItemId)
                .orElseThrow(() -> new RuntimeException("OrderItem not found"));

        existingItem.setProduct(orderItem.getProduct());
        existingItem.setQuantity(orderItem.getQuantity());
        existingItem.setOrder(orderItem.getOrder());

        return orderItemService.saveOrderItem(existingItem);
    }

    @DeleteMapping("/{orderItemId}")
    public void deleteOrderItem(@PathVariable Long orderItemId) {
        orderItemService.deleteOrderItem(orderItemId);
    }
}
