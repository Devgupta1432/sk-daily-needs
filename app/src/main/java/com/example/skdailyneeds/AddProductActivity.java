package com.example.skdailyneeds;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.*;

public class AddProductActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String IMGBB_API_KEY = "12b2030ab7fde001b980293967682212";
    Uri selectedImageUri = null;

    EditText nameInput, priceInput, descriptionInput, categoryInput, imageUrlInput;
    ImageView imagePreview;
    Button uploadImageButton, saveButton;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        nameInput = findViewById(R.id.productNameInput);
        priceInput = findViewById(R.id.productPriceInput);
        descriptionInput = findViewById(R.id.productDescriptionInput);
        categoryInput = findViewById(R.id.productCategoryInput);
        imageUrlInput = findViewById(R.id.productImageUrlInput);
        imagePreview = findViewById(R.id.imagePreview);

        uploadImageButton = findViewById(R.id.uploadImageButton);
        saveButton = findViewById(R.id.saveProductButton);

        db = FirebaseFirestore.getInstance();

        uploadImageButton.setOnClickListener(v -> openFileChooser());

        saveButton.setOnClickListener(v -> {
            String manualImageUrl = imageUrlInput.getText().toString().trim();

            if (!manualImageUrl.isEmpty()) {
                saveProductToFirestore(manualImageUrl);
            } else if (selectedImageUri != null) {
                uploadToImgBB(selectedImageUri);
            } else {
                Toast.makeText(this, "Please select an image or provide a URL", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            imagePreview.setImageURI(selectedImageUri);
            imagePreview.setVisibility(ImageView.VISIBLE);
        }
    }

    private void uploadToImgBB(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] imageBytes = new byte[inputStream.available()];
            inputStream.read(imageBytes);
            inputStream.close();

            String base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP);

            OkHttpClient client = new OkHttpClient();
            RequestBody formBody = new FormBody.Builder()
                    .add("key", IMGBB_API_KEY)
                    .add("image", base64Image)
                    .build();

            Request request = new Request.Builder()
                    .url("https://api.imgbb.com/1/upload")
                    .post(formBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Image upload failed", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful() && response.body() != null) {
                        try {
                            String responseBody = response.body().string();
                            JSONObject json = new JSONObject(responseBody);
                            String imageUrl = json.getJSONObject("data").getString("url");

                            runOnUiThread(() -> saveProductToFirestore(imageUrl));
                        } catch (Exception e) {
                            e.printStackTrace();
                            runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Parsing error", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Image upload failed", Toast.LENGTH_SHORT).show());
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error reading image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProductToFirestore(String imageUrl) {
        String name = nameInput.getText().toString().trim();
        String price = priceInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();

        if (name.isEmpty() || price.isEmpty() || description.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String randomChars = generateRandomString(3);
        String cleanName = name.toLowerCase().replaceAll("\\s+", "_");
        String customId = cleanName + "_" + randomChars;

        Map<String, Object> product = new HashMap<>();
        product.put("name", name);
        product.put("price", price);
        product.put("description", description);
        product.put("category", category);
        product.put("imageUrl", imageUrl);

        db.collection("products")
                .document(customId)
                .set(product)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Product Added", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private String generateRandomString(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            result.append(chars.charAt(index));
        }
        return result.toString();
    }
}
