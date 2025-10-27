package com.IPRWC.webshop_backend.controller;

import com.IPRWC.webshop_backend.model.Product;
import com.IPRWC.webshop_backend.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:4200")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{productId}")
    public Product getProductById(@PathVariable Long productId) {
        return productService.getProductById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        validateProduct(product);
        return productService.saveProduct(product);
    }

    @PutMapping("/{productId}")
    public Product updateProduct(@PathVariable Long productId, @RequestBody Product product) {
        Product existing = productService.getProductById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        validateProduct(product);
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setDescription(product.getDescription());
        existing.setStockAmount(product.getStockAmount());
        existing.setImageUrl(product.getImageUrl());
        existing.setCategory(product.getCategory());

        return productService.saveProduct(existing);
    }

    @DeleteMapping("/{productId}")
    public void deleteProduct(@PathVariable Long productId) {
        productService.deleteProduct(productId);
    }


    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new RuntimeException("Product name cannot be empty");
        }
        if (product.getStockAmount() < 0) {
            throw new RuntimeException("Stock amount cannot be negative");
        }
    }
    }
