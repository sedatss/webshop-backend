package com.IPRWC.webshop_backend.service;

import com.IPRWC.webshop_backend.model.Order;
import com.IPRWC.webshop_backend.model.OrderItem;
import com.IPRWC.webshop_backend.model.Product;
import com.IPRWC.webshop_backend.model.User;
import com.IPRWC.webshop_backend.repository.OrderRepository;
import com.IPRWC.webshop_backend.repository.ProductRepository;
import com.IPRWC.webshop_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    @Transactional
    public Order saveOrder(Order order) {
        if (order.getUser() != null && order.getUser().getUserId() != null) {
            User existingUser = userRepository.findById(order.getUser().getUserId())
                    .orElseThrow(() -> new RuntimeException("Users not found"));
            order.setUser(existingUser);
        }

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findById(item.getProduct().getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));
                item.setProduct(product);
                item.setOrder(order);
            }
        }

        return orderRepository.saveAndFlush(order);
    }

    public void deleteOrderById(Long orderId) {
        orderRepository.deleteById(orderId);
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUser_UserId(userId);
    }
}
