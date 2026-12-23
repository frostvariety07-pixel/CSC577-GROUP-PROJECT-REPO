package com.csc557.pantrytracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.csc557.pantrytracker.model.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the categories table. Owner: Member 4 (F7 Manage Categories).
 * Also used by Add/Edit Item to fill the category Spinner.
 */
public class CategoryDao {

    private final DatabaseHelper dbHelper;

    public CategoryDao(Context context) {
        dbHelper = DatabaseHelper.getInstance(context);
    }

    /** All categories, A to Z (sorted by SQLite with ORDER BY). */
    public List<Category> getAllCategories() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Category> categories = new ArrayList<>();
        try (Cursor cursor = db.query(DatabaseHelper.TABLE_CATEGORIES, null,
                null, null, null, null, "name COLLATE NOCASE ASC")) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORY_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                categories.add(new Category(id, name));
            }
        }
        return categories;
    }

    /**
     * Adds a category. insertOrThrow() is used on purpose: plain insert() would hide a
     * duplicate name by returning -1, but we want the UNIQUE error so we can tell the user.
     *
     * @throws SQLiteConstraintException if the name already exists
     */
    public long addCategory(String name) throws SQLiteConstraintException {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_NAME, name);
        return db.insertOrThrow(DatabaseHelper.TABLE_CATEGORIES, null, values);
    }

    /** @throws SQLiteConstraintException if another category already has the new name */
    public int renameCategory(long categoryId, String newName) throws SQLiteConstraintException {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_NAME, newName);
        String[] args = {String.valueOf(categoryId)};
        return db.update(DatabaseHelper.TABLE_CATEGORIES, values, "category_id = ?", args);
    }

    /**
     * Deletes a category. If any item (in stock, used or discarded) still uses it,
     * the foreign key ON DELETE RESTRICT stops the delete and SQLite throws.
     *
     * @throws SQLiteConstraintException if the category is still in use
     */
    public int deleteCategory(long categoryId) throws SQLiteConstraintException {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String[] args = {String.valueOf(categoryId)};
        return db.delete(DatabaseHelper.TABLE_CATEGORIES, "category_id = ?", args);
    }
}
