package com.example.skdailyneeds;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    RecyclerView cartRecyclerView;
    TextView totalAmountView;
    Button proceedToPayment;

    CartAdapter adapter;
    List<CartItem> cartItems;

    private static final int UPI_PAYMENT_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartRecyclerView = findViewById(R.id.cartRecyclerView);
        totalAmountView = findViewById(R.id.totalAmount);
        proceedToPayment = findViewById(R.id.paymentButton);

        cartItems = CartManager.getInstance().getCartItems();

        adapter = new CartAdapter(this, cartItems, this::updateTotalAmount);
        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartRecyclerView.setAdapter(adapter);

        updateTotalAmount();

        proceedToPayment.setOnClickListener(v -> {
            String upiId = "9350555767@ptsbi"; // Replace with your actual UPI ID
            String name = "Garment Store";
            String note = "E-commerce Payment";
            String amount = String.valueOf(CartManager.getInstance().getTotalAmount());

            Uri uri = Uri.parse("upi://pay").buildUpon()
                    .appendQueryParameter("pa", upiId)
                    .appendQueryParameter("pn", name)
                    .appendQueryParameter("tn", note)
                    .appendQueryParameter("am", amount)
                    .appendQueryParameter("cu", "INR")
                    .build();

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(uri);

            Intent chooser = Intent.createChooser(intent, "Pay with");

            if (chooser.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(chooser, UPI_PAYMENT_REQUEST_CODE);
            } else {
                Toast.makeText(this, "No UPI app found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalAmount() {
        int total = CartManager.getInstance().getTotalAmount();
        totalAmountView.setText("Total: ₹" + total);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == UPI_PAYMENT_REQUEST_CODE) {
            if (data != null) {
                String response = data.getStringExtra("response");
                if (response != null && response.toLowerCase().contains("status=success")) {
                    Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show();
                    CartManager.getInstance().clearCart();
                    startActivity(new Intent(this, OrderConfirmationActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Payment Cancelled", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
