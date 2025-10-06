package com.example.skdailyneeds;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnAddToCartClickListener {
        void onAddToCartClick(Product product);
    }

    public interface OnWishlistToggleClickListener {
        void onWishlistToggle(Product product);
    }

    private Context context;
    private List<Product> productList;
    private OnProductClickListener clickListener;
    private OnAddToCartClickListener cartClickListener;
    private OnWishlistToggleClickListener wishlistClickListener;

    public ProductAdapter(Context context, List<Product> productList,
                          OnProductClickListener clickListener,
                          OnAddToCartClickListener cartClickListener,
                          OnWishlistToggleClickListener wishlistClickListener) {
        this.context = context;
        this.productList = productList;
        this.clickListener = clickListener;
        this.cartClickListener = cartClickListener;
        this.wishlistClickListener = wishlistClickListener;
    }

    public void updateList(List<Product> newList) {
        this.productList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product_card, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.name.setText(product.getName());
        holder.price.setText("₹" + product.getPrice());

        Glide.with(context).load(product.getImageUrl()).into(holder.image);

        boolean isWishlisted = WishlistManager.getInstance().isWishlisted(product.getId());
        holder.wishlistIcon.setImageResource(isWishlisted ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);

        holder.itemView.setOnClickListener(v -> clickListener.onProductClick(product));
        holder.addToCartBtn.setOnClickListener(v -> cartClickListener.onAddToCartClick(product));

        holder.wishlistIcon.setOnClickListener(v -> {
            boolean nowWishlisted = WishlistManager.getInstance().toggleWishlist(product.getId());
            holder.wishlistIcon.setImageResource(nowWishlisted ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
            wishlistClickListener.onWishlistToggle(product);

            String message = nowWishlisted ? "Added to wishlist" : "Removed from wishlist";
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView name, price;
        ImageView image, wishlistIcon;
        Button addToCartBtn;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.productName);
            price = itemView.findViewById(R.id.productPrice);
            image = itemView.findViewById(R.id.productImage);
            addToCartBtn = itemView.findViewById(R.id.addToCartBtn);
            wishlistIcon = itemView.findViewById(R.id.wishlistIcon);
        }
    }
}
