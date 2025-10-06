package com.example.skdailyneeds;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrderConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        TextView message = findViewById(R.id.confirmationMessage);
        Button viewOrdersButton = findViewById(R.id.viewOrdersButton);

        message.setText("Payment Successful! Your order has been placed.");

        viewOrdersButton.setOnClickListener(v -> {
            Intent intent = new Intent(OrderConfirmationActivity.this, MyOrdersActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
