package com.csc557.pantrytracker.model;

/**
 * One row of the items table, plus two values worked out by SQL when reading:
 * the category's name (JOIN with categories) and the days left until expiry.
 */
public class Item {

    private long id;
    private long categoryId;
    private String categoryName;   // from JOIN, only filled when reading lists
    private String name;
    private int quantity;
    private String unit;
    private String storage;        // Fridge, Freezer or Pantry
    private String expiryDate;     // TEXT in the format yyyy-MM-dd
    private String status;         // IN_STOCK, USED or DISCARDED
    private int daysLeft;          // calculated in SQL; negative = expired

    public Item() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getStorage() { return storage; }
    public void setStorage(String storage) { this.storage = storage; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getDaysLeft() { return daysLeft; }
    public void setDaysLeft(int daysLeft) { this.daysLeft = daysLeft; }
}
