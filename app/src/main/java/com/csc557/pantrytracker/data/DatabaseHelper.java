package com.csc557.pantrytracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Creates and opens the app's local SQLite database (pantry.db).
 *
 * Android calls:
 *   onConfigure() every time the database is opened  -> switch foreign keys on
 *   onCreate()    once, the first time the app runs   -> create tables + default categories
 *   onUpgrade()   when DATABASE_VERSION goes up        -> rebuild the tables
 *
 * The "+" in the CREATE TABLE strings below only splits fixed SQL text across
 * lines so it is readable. No value typed by the user is ever joined into SQL:
 * values always go in through ContentValues or ? placeholders.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pantry.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names, used by the DAO classes with ContentValues and query().
    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_ITEMS = "items";
    public static final String TABLE_SHOPPING_LIST = "shopping_list";

    public static final String COL_CATEGORY_ID = "category_id";   // categories + items
    public static final String COL_NAME = "name";                 // categories + items
    public static final String COL_ITEM_ID = "item_id";           // items + shopping_list
    public static final String COL_QUANTITY = "quantity";         // items + shopping_list
    public static final String COL_UNIT = "unit";
    public static final String COL_STORAGE = "storage";
    public static final String COL_EXPIRY_DATE = "expiry_date";
    public static final String COL_STATUS = "status";
    public static final String COL_ADDED_AT = "added_at";
    public static final String COL_LIST_ID = "list_id";
    public static final String COL_ITEM_NAME = "item_name";
    public static final String COL_IS_BOUGHT = "is_bought";

    private static final String SQL_CREATE_CATEGORIES =
            "CREATE TABLE categories ("
            + " category_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " name TEXT NOT NULL UNIQUE"
            + ")";

    private static final String SQL_CREATE_ITEMS =
            "CREATE TABLE items ("
            + " item_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " category_id INTEGER NOT NULL,"
            + " name TEXT NOT NULL,"
            + " quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity >= 0),"
            + " unit TEXT,"
            + " storage TEXT NOT NULL DEFAULT 'Pantry'"
            + "   CHECK (storage IN ('Fridge','Freezer','Pantry')),"
            + " expiry_date TEXT NOT NULL,"
            + " status TEXT NOT NULL DEFAULT 'IN_STOCK'"
            + "   CHECK (status IN ('IN_STOCK','USED','DISCARDED')),"
            + " added_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),"
            + " FOREIGN KEY (category_id) REFERENCES categories(category_id)"
            + "   ON DELETE RESTRICT"
            + ")";

    private static final String SQL_CREATE_SHOPPING_LIST =
            "CREATE TABLE shopping_list ("
            + " list_id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " item_id INTEGER,"
            + " item_name TEXT NOT NULL,"
            + " quantity INTEGER NOT NULL DEFAULT 1,"
            + " is_bought INTEGER NOT NULL DEFAULT 0 CHECK (is_bought IN (0,1)),"
            + " FOREIGN KEY (item_id) REFERENCES items(item_id) ON DELETE SET NULL"
            + ")";

    private static final String[] DEFAULT_CATEGORIES = {
            "Dairy", "Meat", "Seafood", "Vegetable", "Fruit",
            "Bakery", "Frozen", "Snack", "Drinks", "Others"
    };

    // One shared helper for the whole app, so every screen uses the same open database.
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // SQLite ignores FOREIGN KEY rules unless this is on. Without it,
        // ON DELETE RESTRICT and ON DELETE SET NULL silently do nothing.
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Parent table first: items points to categories, shopping_list points to items.
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_ITEMS);
        db.execSQL(SQL_CREATE_SHOPPING_LIST);
        insertDefaultCategories(db);
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        for (String categoryName : DEFAULT_CATEGORIES) {
            ContentValues values = new ContentValues();
            values.put(COL_NAME, categoryName);
            db.insert(TABLE_CATEGORIES, null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Simple strategy for a student project: drop and rebuild.
        // Child tables first, because of the foreign keys. This deletes all data.
        db.execSQL("DROP TABLE IF EXISTS shopping_list");
        db.execSQL("DROP TABLE IF EXISTS items");
        db.execSQL("DROP TABLE IF EXISTS categories");
        onCreate(db);
    }
}
