package com.example.skdailyneeds;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminViewProductsActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    EditText searchBar;
    List<Product> productList;
    AdminProductAdapter adapter;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_view_products);

        recyclerView = findViewById(R.id.adminRecyclerView);
        searchBar = findViewById(R.id.adminSearchBar);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        db = FirebaseFirestore.getInstance();
        productList = new ArrayList<>();

        loadProducts();

        searchBar.addTextChangedListener(new TextWatcher() {
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        db.collection("products").get().addOnSuccessListener(snapshot -> {
            productList.clear();
            for (QueryDocumentSnapshot doc : snapshot) {
                Product product = doc.toObject(Product.class);
                product.setId(doc.getId());
                productList.add(product);
            }
            adapter = new AdminProductAdapter(this, productList);
            recyclerView.setAdapter(adapter);
        });
    }

    private void filterProducts(String query) {
        List<Product> filtered = new ArrayList<>();
        for (Product p : productList) {
            if (p.getName().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(p);
            }
        }
        adapter.updateList(filtered);
    }
}
