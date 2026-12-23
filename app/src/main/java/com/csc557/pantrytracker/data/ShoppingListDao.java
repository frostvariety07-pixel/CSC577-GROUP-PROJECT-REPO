package com.csc557.pantrytracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.csc557.pantrytracker.model.ShoppingEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the shopping_list table. Owner: Member 4 (F8 Manage Shopping List).
 * addEntry() is also called by Mark as Used (F5).
 */
public class ShoppingListDao {

    private final DatabaseHelper dbHelper;

    public ShoppingListDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /** Entries still to buy first, then bought ones; newest first inside each group. */
    public List<ShoppingEntry> getAllEntries() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<ShoppingEntry> entries = new ArrayList<>();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_SHOPPING_LIST, null,
                null, null, null, null, "is_bought ASC, list_id DESC")) {
            int idCol = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIST_ID);
            int itemIdCol = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_ID);
            int nameCol = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_NAME);
            int qtyCol = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_QUANTITY);
            int boughtCol = cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IS_BOUGHT);
            while (cursor.moveToNext()) {
                Long itemId = cursor.isNull(itemIdCol) ? null : cursor.getLong(itemIdCol);
                entries.add(new ShoppingEntry(
                        cursor.getLong(idCol),
                        itemId,
                        cursor.getString(nameCol),
                        cursor.getInt(qtyCol),
                        cursor.getInt(boughtCol) == 1));
            }
        }
        return entries;
    }

    /**
     * @param itemId the pantry item this entry came from, or null for an entry typed by hand
     * @return the new list_id, or -1 if the insert failed
     */
    public long addEntry(String itemName, int quantity, Long itemId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_ITEM_NAME, itemName);
        values.put(DatabaseHelper.COL_QUANTITY, quantity);
        if (itemId == null) {
            values.putNull(DatabaseHelper.COL_ITEM_ID);
        } else {
            values.put(DatabaseHelper.COL_ITEM_ID, itemId);
        }
        return db.insert(DatabaseHelper.TABLE_SHOPPING_LIST, null, values);
    }

    /** Ticks (1) or unticks (0) an entry. */
    public int setBought(long listId, boolean bought) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_IS_BOUGHT, bought ? 1 : 0);
        String[] args = {String.valueOf(listId)};
        return db.update(DatabaseHelper.TABLE_SHOPPING_LIST, values, "list_id = ?", args);
    }

    public int deleteEntry(long listId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] args = {String.valueOf(listId)};
        return db.delete(DatabaseHelper.TABLE_SHOPPING_LIST, "list_id = ?", args);
    }

    /** Deletes every ticked entry at once. Returns how many were removed. */
    public int clearBought() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_SHOPPING_LIST, "is_bought = ?", new String[]{"1"});
    }
}
