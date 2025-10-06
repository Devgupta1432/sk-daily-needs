package com.example.skdailyneeds;

import java.io.Serializable;

public class Product implements Serializable {
    String productId;
    String name;
    String price;
    String description;
    String category;
    String imageUrl;

    public Product() {
        // Required for Firebase
    }

    public Product(String productId, String name, String price, String description,
                   String category, String imageUrl) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.description = description;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
    public void setId(String id) { this.productId = id; }
    public String getId() {
        return productId;
    }


}
