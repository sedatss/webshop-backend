package com.IPRWC.webshop_backend.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long productId;

    private String name;
    private double price;
    private String description;

    @Column(name="stock_amount")
    private int stockAmount;

    @Column(name="image_url")
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name="category_id")
    @JsonIgnoreProperties("products")
    private Category category;

}
