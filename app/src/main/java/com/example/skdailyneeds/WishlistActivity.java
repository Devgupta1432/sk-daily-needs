package com.example.skdailyneeds;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class WishlistActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> wishlistProducts;
    private TextView emptyStateText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        MaterialToolbar toolbar = findViewById(R.id.wishlistToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recyclerViewWishlist);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        emptyStateText = findViewById(R.id.emptyWishlistText);

        loadWishlistProducts();
    }

    private void loadWishlistProducts() {
        List<String> wishlistIds = new ArrayList<>(WishlistManager.getInstance().getWishlist());
        wishlistProducts = new ArrayList<>();

        for (Product product : ProductCache.getInstance().getAllProducts()) {
            if (wishlistIds.contains(product.getId())) {
                wishlistProducts.add(product);
            }
        }

        if (wishlistProducts.isEmpty()) {
            emptyStateText.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateText.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }

        adapter = new ProductAdapter(
                this,
                wishlistProducts,
                product -> {
                    Intent intent = new Intent(WishlistActivity.this, ProductDetailActivity.class);
                    intent.putExtra("product", product);
                    startActivity(intent);
                },
                product -> {
                    CartManager.getInstance().addToCart(product);
                    Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
                },
                product -> {
                    WishlistManager.getInstance().toggleWishlist(product.getId());
                    loadWishlistProducts(); // Refresh
                }
        );

        recyclerView.setAdapter(adapter);
    }
}
