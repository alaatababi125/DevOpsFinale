package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173") // Required for React
public class ProductController {
    
    private final ProductService productService;

    // Use single constructor injection for your dependencies
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Handles saving new products from the Admin Space
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // Retrieves all products for your storefront
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Retains your exact search/research logic untouched
    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam(value = "query", required = false, defaultValue = "") String query) {
        return productService.searchProducts(query);
    }

    // Handles removing products
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}