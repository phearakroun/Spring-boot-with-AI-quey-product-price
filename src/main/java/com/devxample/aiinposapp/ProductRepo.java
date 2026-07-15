package com.devxample.aiinposapp;

import com.devxample.aiinposapp.model.ProductX;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepo extends JpaRepository<ProductX,Long> {
}
