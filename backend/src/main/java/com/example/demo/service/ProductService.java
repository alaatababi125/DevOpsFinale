



package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product saveProduct(Product product) {
        // Here you could add logic, e.g., validation: 
        // if (product.getPrice() < 0) throw new Exception("Price cannot be negative");
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

	public List<Product> searchProducts(String query) {
		// TODO Auto-generated method stub
		return productRepository.searchByNameOnly(query);
		
	}
}