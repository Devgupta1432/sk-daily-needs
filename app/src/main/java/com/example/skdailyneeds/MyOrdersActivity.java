package com.example.skdailyneeds;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MyOrdersActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        // Later, replace with RecyclerView and order list from database
        TextView orders = findViewById(R.id.ordersText);
        orders.setText("Your orders will appear here.");
    }
}
