package com.example.skdailyneeds;

import java.util.ArrayList;
import java.util.List;

public class ProductCache {
    private static ProductCache instance;
    private final List<Product> productList;

    private ProductCache() {
        productList = new ArrayList<>();
    }

    public static synchronized ProductCache getInstance() {
        if (instance == null) {
            instance = new ProductCache();
        }
        return instance;
    }

    public void addProduct(Product product) {
        productList.add(product);
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(productList);
    }

    public void clear() {
        productList.clear();
    }
}
