package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository; 

    @Autowired
 

    @GetMapping("/all")
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PostMapping("/create")
    @Transactional
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
      try {
          order.setOrderDate(LocalDateTime.now());
          
          // 🎯 FORCE PENDING STATE: Overrides any status sent by the frontend payload
          order.setStatus("PENDING");
          
          System.out.println("📥 Received new order for user: " + order.getUsername() + " | Phone: " + order.getPhoneNumber());

          if (order.getItems() != null && !order.getItems().isEmpty()) {
              for (OrderItem item : order.getItems()) {
                  item.setOrder(order); 
              }
          }

          Order savedOrder = orderRepository.save(order);
          return ResponseEntity.ok(savedOrder);
      } catch (Exception e) {
          System.out.println("❌ Database save failed: " + e.getMessage());
          e.printStackTrace();
          return ResponseEntity.status(500).build();
      }
    }

    @PutMapping("/{id}/status")
    @Transactional
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        return orderRepository.findById(id).map(order -> {
            
            String statusField = payload.get("status");
            if (statusField == null) {
                System.out.println("❌ Error: Missing 'status' key in request body object.");
                return ResponseEntity.badRequest().body("Missing status key.");
            }

            String cleanStatus = statusField.trim().toUpperCase(); 
            String currentStatus = order.getStatus() != null ? order.getStatus().trim().toUpperCase() : "";
            
            System.out.println("======= Processing Order #" + id + " =======");
            System.out.println("Transition: [" + currentStatus + "] -> [" + cleanStatus + "]");

            if ("CONFIRMED".equals(cleanStatus) && !"CONFIRMED".equals(currentStatus)) {
                // 🎯 STOCK MANAGEMENT FIX: Use the EAGER loaded child collection directly from the Order entity
                List<OrderItem> items = order.getItems();
                
                if (items != null && !items.isEmpty()) {
                    System.out.println("Found " + items.size() + " items for Order #" + id + ". Processing stock drops...");
                    for (OrderItem item : items) {
                        Product product = productRepository.findById(item.getProductId())
                            .orElseThrow(() -> new RuntimeException("Product not found ID: " + item.getProductId()));
                        
                        int currentStock = product.getStockQuantity();
                        int quantityNeeded = item.getQuantity();

                        if (currentStock >= quantityNeeded) {
                            int newStock = currentStock - quantityNeeded;
                            product.setStockQuantity(newStock);
                            
                            productRepository.save(product);
                            System.out.println("✅ Stock Reduced: " + product.getName() + " | Old: " + currentStock + " -> New: " + newStock);
                        } else {
                            // Returns clean runtime error alert up to your frontend interface catch block
                            return ResponseEntity.badRequest().body("⚠️ Cannot approve! Out of stock for: " + product.getName());
                        }
                    }
                } else {
                    System.out.println("⚠️ Warning: No matching items found inside order reference context for Order ID: " + id);
                    return ResponseEntity.badRequest().body("Cannot approve an order with no items.");
                }
            }

            order.setStatus(cleanStatus);
            Order updatedOrder = orderRepository.save(order);
            return ResponseEntity.ok(updatedOrder);
            
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/track")
    public ResponseEntity<?> trackOrder(@RequestParam Long id, @RequestParam String phoneNumber) {
        Order order = orderRepository.findById(id).orElse(null);
        
        if (order == null) {
            return ResponseEntity.status(404).body("Order not found!");
        }
        
        if (order.getPhoneNumber() == null) {
            return ResponseEntity.status(403).body("Unauthorized: This order row does not have a linked phone identifier.");
        }
        
        if (!order.getPhoneNumber().trim().equalsIgnoreCase(phoneNumber.trim())) {
            return ResponseEntity.status(403).body("Unauthorized: Phone number mismatch for this Order ID.");
        }
        
        return ResponseEntity.ok(order);
    }
}