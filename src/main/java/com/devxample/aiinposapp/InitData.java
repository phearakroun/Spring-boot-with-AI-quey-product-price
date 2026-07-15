package com.devxample.aiinposapp;

import com.devxample.aiinposapp.model.ProductX;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

//@Component
@Service
@RequiredArgsConstructor
public class InitData {
    private final ProductRepo repo;

//    @PostConstruct
    void init(){

        final List<ProductX> products = new ArrayList<>();

        products.add(new ProductX("Wireless Mouse", "Electronics", 25.99, "Compact wireless mouse with USB receiver", 120));
        products.add(new ProductX("Mechanical Keyboard", "Electronics", 89.99, "RGB backlit mechanical keyboard", 45));
        products.add(new ProductX( "Office Chair", "Furniture", 149.50, "Ergonomic office chair with lumbar support", 30));
        products.add(new ProductX( "Standing Desk", "Furniture", 320.00, "Electric height-adjustable standing desk", 15));
        products.add(new ProductX( "USB-C Hub", "Electronics", 34.99, "7-in-1 USB-C hub with HDMI and SD card slots", 200));
        products.add(new ProductX( "Noise Cancelling Headphones", "Electronics", 199.99, "Over-ear headphones with active noise cancellation", 60));
        products.add(new ProductX( "Desk Lamp", "Furniture", 22.49, "LED desk lamp with adjustable brightness", 80));
        products.add(new ProductX( "Webcam 1080p", "Electronics", 45.00, "Full HD webcam with built-in microphone", 95));
        products.add(new ProductX( "Bookshelf", "Furniture", 75.00, "5-tier wooden bookshelf", 25));
        products.add(new ProductX( "Portable SSD 1TB", "Electronics", 109.99, "High-speed portable external SSD", 70));

        repo.saveAll(products);
    }
}
