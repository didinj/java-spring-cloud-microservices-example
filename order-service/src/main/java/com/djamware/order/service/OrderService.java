package com.djamware.order.service;

import com.djamware.order.client.ProductClient;
import com.djamware.order.dto.Product;
import com.djamware.order.entity.Order;
import com.djamware.order.repository.OrderRepository;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.circuitBreakerFactory = circuitBreakerFactory;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public Order save(Order order) {
        Product product = getProduct(order.getProductId());

        order.setPrice(product.getPrice());
        order.setStatus("NEW");

        return orderRepository.save(order);
    }

    public void deleteById(Long id) {
        orderRepository.deleteById(id);
    }

    private Product getProduct(Long productId) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");

        return circuitBreaker.run(
                () -> productClient.findById(productId),
                throwable -> getProductFallback(productId));
    }

    private Product getProductFallback(Long productId) {
        throw new IllegalStateException(
                "Unable to retrieve product " + productId);
    }
}