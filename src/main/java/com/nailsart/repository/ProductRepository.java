package com.nailsart.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nailsart.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    
}
