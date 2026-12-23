package com.csc557.pantrytracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.csc557.pantrytracker.model.Item;
import com.csc557.pantrytracker.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the items table.
 *
 * Owners: getInStockItems, getExpiringSoonItems  -> Member 1 (F1, F6)
 *         getItemById, addItem, updateItem       -> Member 2 (F2, F3)
 *         updateStatus, deleteItem               -> Member 3 (F4, F5)
 *
 * Every value goes in through a ? placeholder or ContentValues.
 * Filtering (WHERE) and sorting (ORDER BY) are done by SQLite, not by Java loops.
 */
public class ItemDao {

    // F1: items still in stock, nearest expiry first.
    // JOIN gives the category name; julianday() gives the whole days from today to the expiry date.
    // 'localtime' matters: Malaysia is UTC+8, so plain date('now') is yesterday before 8 am.
    private static final String SQL_IN_STOCK =
            "SELECT i.item_id, i.category_id, c.name AS category_name, i.name, i.quantity,"
            + " i.unit, i.storage, i.expiry_date, i.status,"
            + " CAST(julianday(i.expiry_date) - julianday(date('now','localtime')) AS INTEGER) AS days_left"
            + " FROM items i JOIN categories c ON i.category_id = c.category_id"
            + " WHERE i.status = ?"
            + " ORDER BY i.expiry_date ASC, i.name ASC";

    // F6: in-stock items that have expired or expire within N days.
    // The second ? receives a date modifier such as "+3 days".
    private static final String SQL_EXPIRING_SOON =
            "SELECT i.item_id, i.category_id, c.name AS category_name, i.name, i.quantity,"
            + " i.unit, i.storage, i.expiry_date, i.status,"
            + " CAST(julianday(i.expiry_date) - julianday(date('now','localtime')) AS INTEGER) AS days_left"
            + " FROM items i JOIN categories c ON i.category_id = c.category_id"
            + " WHERE i.status = ? AND i.expiry_date <= date('now','localtime', ?)"
            + " ORDER BY i.expiry_date ASC, i.name ASC";

    private final DatabaseHelper dbHelper;

    public ItemDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    // ---------- F1 View Pantry ----------
    public List<Item> getInStockItems() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Item> items = new ArrayList<>();
        try (Cursor cursor = db.rawQuery(SQL_IN_STOCK, new String[]{Constants.STATUS_IN_STOCK})) {
            while (cursor.moveToNext()) {
                items.add(readItemWithCategory(cursor));
            }
        }
        return items;
    }

    // ---------- F6 View Expiring Soon ----------
    public List<Item> getExpiringSoonItems(int days) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Item> items = new ArrayList<>();
        String[] args = {Constants.STATUS_IN_STOCK, "+" + days + " days"};
        try (Cursor cursor = db.rawQuery(SQL_EXPIRING_SOON, args)) {
            while (cursor.moveToNext()) {
                items.add(readItemWithCategory(cursor));
            }
        }
        return items;
    }

    // ---------- F3 Update Item: load one item into the form ----------
    public Item getItemById(long itemId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] args = {String.valueOf(itemId)};
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_ITEMS, null,
                "item_id = ?", args, null, null, null)) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            Item item = new Item();
            item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_ID)));
            item.setCategoryId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID)));
            item.setName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
            item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_QUANTITY)));
            item.setUnit(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT)));
            item.setStorage(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STORAGE)));
            item.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EXPIRY_DATE)));
            item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STATUS)));
            return item;
        }
    }

    // ---------- F2 Add Item ----------
    /** Returns the new item_id, or -1 if the insert failed. */
    public long addItem(Item item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = toContentValues(item);
        values.put(DatabaseHelper.COL_STATUS, Constants.STATUS_IN_STOCK);
        return db.insert(DatabaseHelper.TABLE_ITEMS, null, values);
    }

    // ---------- F3 Update Item ----------
    /** Returns the number of rows changed (1 when it worked). */
    public int updateItem(Item item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] args = {String.valueOf(item.getId())};
        return db.update(DatabaseHelper.TABLE_ITEMS, toContentValues(item), "item_id = ?", args);
    }

    // ---------- F5 Mark as Used / Discarded ----------
    /** The row stays in the table; only its status changes, so it leaves the pantry lists. */
    public int updateStatus(long itemId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_STATUS, newStatus);
        String[] args = {String.valueOf(itemId)};
        return db.update(DatabaseHelper.TABLE_ITEMS, values, "item_id = ?", args);
    }

    // ---------- F4 Delete Item ----------
    /** Linked shopping_list rows keep their entry: ON DELETE SET NULL clears their item_id. */
    public int deleteItem(long itemId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] args = {String.valueOf(itemId)};
        return db.delete(DatabaseHelper.TABLE_ITEMS, "item_id = ?", args);
    }

    // ---------- helpers ----------
    private ContentValues toContentValues(Item item) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CATEGORY_ID, item.getCategoryId());
        values.put(DatabaseHelper.COL_NAME, item.getName());
        values.put(DatabaseHelper.COL_QUANTITY, item.getQuantity());
        values.put(DatabaseHelper.COL_UNIT, item.getUnit());
        values.put(DatabaseHelper.COL_STORAGE, item.getStorage());
        values.put(DatabaseHelper.COL_EXPIRY_DATE, item.getExpiryDate());
        return values;
    }

    private Item readItemWithCategory(Cursor cursor) {
        Item item = new Item();
        item.setId(cursor.getLong(cursor.getColumnIndexOrThrow("item_id")));
        item.setCategoryId(cursor.getLong(cursor.getColumnIndexOrThrow("category_id")));
        item.setCategoryName(cursor.getString(cursor.getColumnIndexOrThrow("category_name")));
        item.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
        item.setUnit(cursor.getString(cursor.getColumnIndexOrThrow("unit")));
        item.setStorage(cursor.getString(cursor.getColumnIndexOrThrow("storage")));
        item.setExpiryDate(cursor.getString(cursor.getColumnIndexOrThrow("expiry_date")));
        item.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
        item.setDaysLeft(cursor.getInt(cursor.getColumnIndexOrThrow("days_left")));
        return item;
    }
}
