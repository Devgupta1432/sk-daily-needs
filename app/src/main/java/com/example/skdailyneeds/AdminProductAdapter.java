package com.example.skdailyneeds;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.ViewHolder> {
    Context context;
    List<Product> products;

    public AdminProductAdapter(Context context, List<Product> products) {
        this.context = context;
        this.products = products;
    }

    public void updateList(List<Product> newList) {
        this.products = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, price;
        ImageView image;
        Button deleteBtn, updateBtn;

        public ViewHolder(View view) {
            super(view);
            name = view.findViewById(R.id.adminProductName);
            price = view.findViewById(R.id.adminProductPrice);
            image = view.findViewById(R.id.adminProductImage);
            deleteBtn = view.findViewById(R.id.deleteProductButton);
            updateBtn = view.findViewById(R.id.updateProductButton);
        }
    }

    @NonNull
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ViewHolder(view);
    }

    public void onBindViewHolder(ViewHolder holder, int position) {
        Product p = products.get(position);
        holder.name.setText(p.getName());
        holder.price.setText("₹" + p.getPrice());
        Glide.with(context).load(p.getImageUrl()).into(holder.image);

        holder.deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Confirm Delete")
                    .setMessage("Delete " + p.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        FirebaseFirestore.getInstance().collection("products")
                                .document(p.getId()).delete()
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                                    products.remove(position);
                                    notifyItemRemoved(position);
                                });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.updateBtn.setOnClickListener(v -> {
            Intent i = new Intent(context, UpdateProductActivity.class);
            i.putExtra("product", p);
            context.startActivity(i);
        });
    }

    public int getItemCount() {
        return products.size();
    }
}
