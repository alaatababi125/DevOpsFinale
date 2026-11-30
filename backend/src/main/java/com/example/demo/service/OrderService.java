package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public Order confirmOrder(Long orderId) {
        // 1. Find the pending order
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
            
        // 2. Prevent double-decrementing if already confirmed
        // Note: Change "CONFIRMED" to match your actual Status Enum or String value if different
        if ("CONFIRMED".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalStateException("Order is already confirmed.");
        }
        
        // 3. Loop through items and deduct inventory *ONLY NOW*
     // Loop through items and deduct inventory *ONLY NOW*
        for (OrderItem item : order.getItems()) {
            
            // FIX: Use productRepository to fetch the product using the ID directly!
            Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + item.getProductId()));
            
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Not enough stock for: " + product.getName());
            }
            
            // Deduct the quantity safely
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }
        
        // 4. Update order status to let the client track it
        order.setStatus("CONFIRMED");
        return orderRepository.save(order);
    }
}