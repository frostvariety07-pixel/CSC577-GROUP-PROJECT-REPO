package com.csc557.pantrytracker.util;

/**
 * Values shared by the whole app. Everyone uses these names instead of typing
 * the strings again, so a change here updates every screen at once.
 */
public final class Constants {

    private Constants() {
        // No objects of this class: it only holds constants.
    }

    // An item is "expiring soon" when it has expired, or expires within this many days.
    // Used by the Pantry colours and the Expiring Soon query.
    // Week 14 live change "3 to 5 days" = change this one number.
    public static final int EXPIRING_SOON_DAYS = 3;

    // Intent extra: when the form receives an item id, it opens in Edit mode.
    public static final String EXTRA_ITEM_ID = "item_id";

    // Values allowed in items.status (must match the CHECK constraint).
    public static final String STATUS_IN_STOCK = "IN_STOCK";
    public static final String STATUS_USED = "USED";
    public static final String STATUS_DISCARDED = "DISCARDED";

    // Values allowed in items.storage (must match the CHECK constraint).
    public static final String STORAGE_FRIDGE = "Fridge";
    public static final String STORAGE_FREEZER = "Freezer";
    public static final String STORAGE_PANTRY = "Pantry";

    // Dates are saved in SQLite as TEXT "2026-12-15" so they sort correctly,
    // and shown on screen as "15 Dec 2026".
    public static final String DB_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_DATE_FORMAT = "d MMM yyyy";
}
