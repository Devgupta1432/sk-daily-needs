package com.example.skdailyneeds;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class MyAccountActivity extends AppCompatActivity {

    EditText editName, editPhone, editAddress;
    TextView userEmail;
    Button saveButton;

    FirebaseFirestore db;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editAddress = findViewById(R.id.editAddress);
        userEmail = findViewById(R.id.userEmail);
        saveButton = findViewById(R.id.saveButton);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            userEmail.setText("Email: " + user.getEmail());

            // Load existing profile data from Firestore
            loadUserProfile();
        }

        saveButton.setOnClickListener(v -> saveUserProfile());
    }

    private void loadUserProfile() {
        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String phone = documentSnapshot.getString("phone");
                        String address = documentSnapshot.getString("address");

                        if (name != null) editName.setText(name);
                        if (phone != null) editPhone.setText(phone);
                        if (address != null) editAddress.setText(address);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(MyAccountActivity.this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveUserProfile() {
        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String address = editAddress.getText().toString().trim();

        if (name.isEmpty()) {
            editName.setError("Name is required");
            editName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            editPhone.setError("Phone number is required");
            editPhone.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            editAddress.setError("Address is required");
            editAddress.requestFocus();
            return;
        }

        // Prepare data map
        UserProfile userProfile = new UserProfile(name, phone, address);

        db.collection("users")
                .document(user.getUid())
                .set(userProfile)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(MyAccountActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(MyAccountActivity.this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Create UserProfile class as Firestore data model
    public static class UserProfile {
        private String name;
        private String phone;
        private String address;

        public UserProfile() {
            // empty constructor needed for Firestore
        }

        public UserProfile(String name, String phone, String address) {
            this.name = name;
            this.phone = phone;
            this.address = address;
        }

        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
    }
}
