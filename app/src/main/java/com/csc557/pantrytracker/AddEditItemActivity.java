package com.csc557.pantrytracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.csc557.pantrytracker.data.CategoryDao;
import com.csc557.pantrytracker.data.ItemDao;
import com.csc557.pantrytracker.model.Category;
import com.csc557.pantrytracker.model.Item;
import com.csc557.pantrytracker.util.Constants;
import com.csc557.pantrytracker.util.DateUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.List;

/**
 * F2 Add Item and F3 Update Item. Owner: Member 2.
 *
 * Opened without an item id   -> Add mode   -> INSERT
 * Opened with EXTRA_ITEM_ID   -> Edit mode  -> form filled from the database, then UPDATE
 */
public class AddEditItemActivity extends AppCompatActivity {

    private static final long NO_ID = -1;
    private static final String STATE_EXPIRY = "state_expiry";

    private ItemDao itemDao;

    private TextInputLayout layoutName;
    private TextInputLayout layoutQuantity;
    private TextInputLayout layoutExpiry;
    private TextInputEditText editName;
    private TextInputEditText editQuantity;
    private TextInputEditText editUnit;
    private TextInputEditText editExpiry;
    private Spinner spinnerCategory;
    private MaterialButtonToggleGroup toggleStorage;

    private List<Category> categories;
    private long editingItemId = NO_ID;
    private String selectedExpiryDate;   // "yyyy-MM-dd", or null until a date is picked

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_edit_item);

        // Pad for the system bars and the keyboard, so the ScrollView shrinks above the keyboard.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        itemDao = new ItemDao(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        layoutName = findViewById(R.id.layout_name);
        layoutQuantity = findViewById(R.id.layout_quantity);
        layoutExpiry = findViewById(R.id.layout_expiry);
        editName = findViewById(R.id.edit_name);
        editQuantity = findViewById(R.id.edit_quantity);
        editUnit = findViewById(R.id.edit_unit);
        editExpiry = findViewById(R.id.edit_expiry);
        spinnerCategory = findViewById(R.id.spinner_category);
        toggleStorage = findViewById(R.id.toggle_storage);
        MaterialButton btnSave = findViewById(R.id.btn_save);

        toolbar.setNavigationOnClickListener(v -> finish());
        setupCategorySpinner();

        // The date field is not typed into: tapping it or its calendar icon opens the DatePicker.
        editExpiry.setOnClickListener(v -> showDatePicker());
        layoutExpiry.setEndIconOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveItem());

        editingItemId = getIntent().getLongExtra(Constants.EXTRA_ITEM_ID, NO_ID);
        if (editingItemId == NO_ID) {
            toolbar.setTitle(R.string.title_add_item);
            btnSave.setText(R.string.save_item);
        } else {
            toolbar.setTitle(R.string.title_edit_item);
            btnSave.setText(R.string.save_changes);
            if (savedInstanceState == null) {
                loadItemIntoForm(editingItemId);
            }
        }

        // After a rotation the text fields restore themselves; the picked date is restored here.
        if (savedInstanceState != null) {
            selectedExpiryDate = savedInstanceState.getString(STATE_EXPIRY);
            showSelectedExpiry();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_EXPIRY, selectedExpiryDate);
    }

    // ---------- Category Spinner (loaded from SQLite) ----------
    private void setupCategorySpinner() {
        categories = new CategoryDao(this).getAllCategories();
        ArrayAdapter<Category> adapter =
                new ArrayAdapter<>(this, R.layout.spinner_item, categories);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    // ---------- F3: fill the form with the saved item ----------
    private void loadItemIntoForm(long itemId) {
        Item item = itemDao.getItemById(itemId);
        if (item == null) {
            Toast.makeText(this, R.string.error_item_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        editName.setText(item.getName());
        editQuantity.setText(String.valueOf(item.getQuantity()));
        editUnit.setText(item.getUnit());
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == item.getCategoryId()) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
        toggleStorage.check(buttonIdForStorage(item.getStorage()));
        selectedExpiryDate = item.getExpiryDate();
        showSelectedExpiry();
    }

    // ---------- DatePicker ----------
    private void showDatePicker() {
        LocalDate start = (selectedExpiryDate != null)
                ? DateUtils.parseDbDate(selectedExpiryDate)
                : LocalDate.now();
        // DatePickerDialog counts months 0 to 11; LocalDate counts 1 to 12.
        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, dayOfMonth) -> {
                    selectedExpiryDate = DateUtils.toDbDate(year, month + 1, dayOfMonth);
                    showSelectedExpiry();
                    layoutExpiry.setError(null);
                },
                start.getYear(), start.getMonthValue() - 1, start.getDayOfMonth());
        dialog.show();
    }

    private void showSelectedExpiry() {
        editExpiry.setText(selectedExpiryDate == null ? "" : DateUtils.toDisplayDate(selectedExpiryDate));
    }

    // ---------- Validate, then INSERT (F2) or UPDATE (F3) ----------
    private void saveItem() {
        layoutName.setError(null);
        layoutQuantity.setError(null);
        layoutExpiry.setError(null);

        String name = textOf(editName);
        String unit = textOf(editUnit);
        int quantity = parseQuantity(textOf(editQuantity));
        Category category = (Category) spinnerCategory.getSelectedItem();

        boolean valid = true;
        if (name.isEmpty()) {
            layoutName.setError(getString(R.string.error_name_required));
            valid = false;
        }
        if (quantity < 1) {
            layoutQuantity.setError(getString(R.string.error_quantity));
            valid = false;
        }
        if (selectedExpiryDate == null) {
            layoutExpiry.setError(getString(R.string.error_expiry_required));
            valid = false;
        }
        if (category == null) {
            Toast.makeText(this, R.string.error_no_category, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) {
            return;
        }

        Item item = new Item();
        item.setName(name);
        item.setQuantity(quantity);
        item.setUnit(unit.isEmpty() ? null : unit);
        item.setCategoryId(category.getId());
        item.setStorage(selectedStorage());
        item.setExpiryDate(selectedExpiryDate);

        boolean saved;
        if (editingItemId == NO_ID) {
            saved = itemDao.addItem(item) != -1;
            if (saved) {
                Toast.makeText(this, getString(R.string.msg_item_added, name), Toast.LENGTH_SHORT).show();
            }
        } else {
            item.setId(editingItemId);
            saved = itemDao.updateItem(item) == 1;
            if (saved) {
                Toast.makeText(this, getString(R.string.msg_item_updated, name), Toast.LENGTH_SHORT).show();
            }
        }

        if (saved) {
            finish();   // back to the list, which reloads itself in onResume()
        } else {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    // ---------- helpers ----------
    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    /** Returns 0 for empty or invalid input, so validation rejects it. */
    private int parseQuantity(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String selectedStorage() {
        int checkedId = toggleStorage.getCheckedButtonId();
        if (checkedId == R.id.btn_fridge) {
            return Constants.STORAGE_FRIDGE;
        } else if (checkedId == R.id.btn_freezer) {
            return Constants.STORAGE_FREEZER;
        } else {
            return Constants.STORAGE_PANTRY;
        }
    }

    private int buttonIdForStorage(String storage) {
        if (Constants.STORAGE_FRIDGE.equals(storage)) {
            return R.id.btn_fridge;
        } else if (Constants.STORAGE_FREEZER.equals(storage)) {
            return R.id.btn_freezer;
        } else {
            return R.id.btn_pantry;
        }
    }
}
