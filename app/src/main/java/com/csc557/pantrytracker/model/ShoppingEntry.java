package com.csc557.pantrytracker.model;

/**
 * One row of the shopping_list table.
 */
public class ShoppingEntry {

    private long id;
    private Long itemId;       // null when the entry was typed in by hand
    private String itemName;
    private int quantity;
    private boolean bought;    // is_bought: 1 = true, 0 = false

    public ShoppingEntry(long id, Long itemId, String itemName, int quantity, boolean bought) {
        this.id = id;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.bought = bought;
    }

    public long getId() { return id; }
    public Long getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public boolean isBought() { return bought; }
}
