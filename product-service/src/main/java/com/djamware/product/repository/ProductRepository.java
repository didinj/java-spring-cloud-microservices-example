package com.djamware.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.djamware.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

}
