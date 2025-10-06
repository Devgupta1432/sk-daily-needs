package com.example.skdailyneeds;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class UpdateProductActivity extends AppCompatActivity {
    EditText nameEdit, priceEdit, imageEdit;
    Button updateBtn;
    Product product;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_product);

        nameEdit = findViewById(R.id.updateName);
        priceEdit = findViewById(R.id.updatePrice);
        imageEdit = findViewById(R.id.updateImageUrl);
        updateBtn = findViewById(R.id.updateBtn);
        db = FirebaseFirestore.getInstance();

        // Get product passed from adapter
        product = (Product) getIntent().getSerializableExtra("product");

        // Set current values
        if (product != null) {
            nameEdit.setText(product.getName());
            priceEdit.setText(product.getPrice()); // price is a String
            imageEdit.setText(product.getImageUrl());
        }

        updateBtn.setOnClickListener(v -> {
            String newName = nameEdit.getText().toString().trim();
            String newPrice = priceEdit.getText().toString().trim(); // Keep as String
            String newImageUrl = imageEdit.getText().toString().trim();

            if (newName.isEmpty() || newPrice.isEmpty() || newImageUrl.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ Store price as String to avoid Firestore cast errors
            db.collection("products").document(product.getId())
                    .update(
                            "name", newName,
                            "price", newPrice, // <-- Keep price as String
                            "imageUrl", newImageUrl
                    )
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Product updated!", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to the product list
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
                    );
        });
    }
}
