package com.example.skdailyneeds;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class AdminDashboardActivity extends Activity {
    Button addProductButton, viewProductButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        addProductButton = findViewById(R.id.addProductButton);
        viewProductButton = findViewById(R.id.viewProductButton);

        addProductButton.setOnClickListener(v ->
                startActivity(new Intent(this, AddProductActivity.class)));

        viewProductButton.setOnClickListener(v ->
                startActivity(new Intent(this, AdminViewProductsActivity.class)));
    }
}
