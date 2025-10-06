package com.example.skdailyneeds;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private ImageView menuIcon;
    private ImageView wishlistIcon;
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList;
    private FirebaseFirestore db;
    private EditText searchBar;
    private ImageView cartIcon;
    private TextView cartBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        // ✅ Initialize WishlistManager early
        WishlistManager.init(this);

        drawerLayout = findViewById(R.id.drawerLayout);
        menuIcon = findViewById(R.id.menuIcon);
        wishlistIcon = findViewById(R.id.wishlistIcon);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchBar = findViewById(R.id.searchBar);
        db = FirebaseFirestore.getInstance();
        productList = new ArrayList<>();

        cartIcon = findViewById(R.id.cartIcon);
        cartBadge = findViewById(R.id.cartBadge);

        // Open drawer
        menuIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Open CartActivity
        cartIcon.setOnClickListener(v -> {
            startActivity(new Intent(UserDashboardActivity.this, CartActivity.class));
        });

        // Open WishlistActivity
        wishlistIcon.setOnClickListener(v -> {
            startActivity(new Intent(UserDashboardActivity.this, WishlistActivity.class));
        });

        NavigationView navigationView = findViewById(R.id.navigationView);
        View headerView = navigationView.getHeaderView(0);
        TextView headerName = headerView.findViewById(R.id.headerName);
        TextView navMyAccount = headerView.findViewById(R.id.navMyAccount);
        navMyAccount.setOnClickListener(v -> {
            startActivity(new Intent(UserDashboardActivity.this, MyAccountActivity.class));
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            String email = user.getEmail();
            String displayName = (name != null && !name.isEmpty()) ? name : (email != null) ? email.split("@")[0] : "User";
            headerName.setText("Welcome, " + displayName + "!");
        }

        TextView navLogout = headerView.findViewById(R.id.navLogout);
        navLogout.setOnClickListener(v -> showLogoutConfirmationDialog());

        updateCartBadge();
        loadProducts();

        searchBar.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            public void afterTextChanged(Editable s) {}
        });
    }

    private void showLogoutConfirmationDialog() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialogInterface, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.WHITE);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.WHITE);
    }

    private void performLogout() {
        FirebaseAuth.getInstance().signOut();
        SharedPreferences preferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        preferences.edit().clear().apply();
        Toast.makeText(this, "Logout successful", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void updateCartBadge() {
        int cartSize = CartManager.getInstance().getCartItems().size();
        if (cartSize > 0) {
            cartBadge.setVisibility(View.VISIBLE);
            cartBadge.setText(String.valueOf(cartSize));
        } else {
            cartBadge.setVisibility(View.GONE);
        }
    }

    private void loadProducts() {
        db.collection("products")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    ProductCache.getInstance().clear(); // Clear old cache

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String productId = doc.getId();
                        String name = doc.getString("name");
                        String price = doc.getString("price");
                        String category = doc.getString("category");
                        String description = doc.getString("description");
                        String imageUrl = doc.getString("imageUrl");

                        if (name != null && price != null && category != null && description != null && imageUrl != null) {
                            Product product = new Product(productId, name, price, description, category, imageUrl);
                            productList.add(product);
                            ProductCache.getInstance().addProduct(product); // ✅ Add to cache
                        }
                    }

                    adapter = new ProductAdapter(
                            UserDashboardActivity.this,
                            productList,
                            product -> {
                                Intent intent = new Intent(UserDashboardActivity.this, ProductDetailActivity.class);
                                intent.putExtra("product", product);
                                startActivity(intent);
                            },
                            product -> {
                                CartManager.getInstance().addToCart(product);
                                updateCartBadge();
                                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
                            },
                            product -> {
                                adapter.notifyDataSetChanged(); // Wishlist toggle already handled
                            }
                    );

                    recyclerView.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load products: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void filterProducts(String query) {
        List<Product> filteredList = new ArrayList<>();
        for (Product product : productList) {
            if (product.getName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(product);
            }
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No products found!", Toast.LENGTH_SHORT).show();
        }

        adapter.updateList(filteredList);
    }
}
