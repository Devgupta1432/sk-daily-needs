package com.example.skdailyneeds;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class ProductDetailActivity extends AppCompatActivity {

    TextView nameView, priceView, descriptionView, categoryView;
    ImageView productImage;
    Button addToCartButton, goToCartButton;
    Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        nameView = findViewById(R.id.productName);
        priceView = findViewById(R.id.productPrice);
        descriptionView = findViewById(R.id.productDescription);
        categoryView = findViewById(R.id.productCategory);
        productImage = findViewById(R.id.productImage);
        addToCartButton = findViewById(R.id.addToCartButton);
        goToCartButton = findViewById(R.id.goToCartButton); // New Button (must be in layout)

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("product")) {
            product = (Product) intent.getSerializableExtra("product");

            nameView.setText(product.getName());
            priceView.setText("₹" + product.getPrice());
            descriptionView.setText(product.getDescription());
            categoryView.setText(product.getCategory());

            Glide.with(this).load(product.getImageUrl()).into(productImage);
        }

        addToCartButton.setOnClickListener(v -> {
            CartManager.getInstance().addToCart(product);
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
        });

        goToCartButton.setOnClickListener(v -> {
            Intent intent1 = new Intent(ProductDetailActivity.this, CartActivity.class);
            startActivity(intent1);
        });
    }
}
