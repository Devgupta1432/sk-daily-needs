package com.example.skdailyneeds;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartItems;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onCartChanged();
    }

    public CartAdapter(Context context, List<CartItem> cartItems, OnCartChangeListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);

        holder.name.setText(item.getProduct().getName());
        holder.price.setText("₹" + item.getTotalPrice());
        holder.quantity.setText(String.valueOf(item.getQuantity()));

        // Load product image using Glide
        Glide.with(context)
                .load(item.getProduct().getImageUrl())
                .placeholder(R.drawable.placeholder) // Make sure you have a placeholder image in res/drawable
                .error(R.drawable.error_image)       // Make sure you have an error fallback image
                .into(holder.image);

        holder.increment.setOnClickListener(v -> {
            item.incrementQuantity();
            notifyItemChanged(position);
            listener.onCartChanged();
        });

        holder.decrement.setOnClickListener(v -> {
            item.decrementQuantity();
            notifyItemChanged(position);
            listener.onCartChanged();
        });

        holder.delete.setOnClickListener(v -> {
            CartManager.getInstance().removeFromCart(position);
            notifyItemRemoved(position);
            listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, quantity;
        ImageButton increment, decrement;
        Button delete;
        ImageView image;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.cartItemName);
            price = itemView.findViewById(R.id.cartItemPrice);
            quantity = itemView.findViewById(R.id.cartItemQuantity);
            increment = itemView.findViewById(R.id.incrementButton);
            decrement = itemView.findViewById(R.id.decrementButton);
            delete = itemView.findViewById(R.id.deleteButton);
            image = itemView.findViewById(R.id.cartItemImage);
        }
    }
}
