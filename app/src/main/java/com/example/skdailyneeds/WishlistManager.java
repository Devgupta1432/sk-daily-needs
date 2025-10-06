package com.example.skdailyneeds;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class WishlistManager {

    private static final String PREF_NAME = "WishlistPrefs";
    private static final String KEY_WISHLIST = "wishlist_product_ids";

    private static WishlistManager instance;
    private final SharedPreferences preferences;
    private final Set<String> wishlistProductIds;

    private WishlistManager(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        wishlistProductIds = new HashSet<>(preferences.getStringSet(KEY_WISHLIST, new HashSet<>()));
    }

    public static void init(Context context) {
        if (instance == null) {
            instance = new WishlistManager(context);
        }
    }

    public static WishlistManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("WishlistManager is not initialized. Call init(context) first.");
        }
        return instance;
    }

    public boolean isWishlisted(String productId) {
        return wishlistProductIds.contains(productId);
    }

    public void addToWishlist(String productId) {
        if (wishlistProductIds.add(productId)) {
            saveWishlist();
        }
    }

    public void removeFromWishlist(String productId) {
        if (wishlistProductIds.remove(productId)) {
            saveWishlist();
        }
    }

    public boolean toggleWishlist(String productId) {
        if (isWishlisted(productId)) {
            removeFromWishlist(productId);
            return false; // now removed
        } else {
            addToWishlist(productId);
            return true; // now added
        }
    }


    public Set<String> getWishlist() {
        return new HashSet<>(wishlistProductIds); // return a copy
    }

    private void saveWishlist() {
        preferences.edit().putStringSet(KEY_WISHLIST, wishlistProductIds).apply();
    }
}
