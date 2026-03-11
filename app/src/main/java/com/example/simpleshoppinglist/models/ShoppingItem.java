package com.example.simpleshoppinglist.models;

public class ShoppingItem {
    private int id;
    private String name;
    private int shopId;
    private boolean isPurchased;
    private boolean isFavorite;

    public ShoppingItem(int id, String name, int shopId, boolean isPurchased, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.shopId = shopId;
        this.isPurchased = isPurchased;
        this.isFavorite = isFavorite;
    }

    public ShoppingItem(String name, int shopId) {
        this.name = name;
        this.shopId = shopId;
        this.isPurchased = false;
        this.isFavorite = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getShopId() { return shopId; }
    public void setShopId(int shopId) { this.shopId = shopId; }

    public boolean isPurchased() { return isPurchased; }
    public void setPurchased(boolean purchased) { isPurchased = purchased; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}