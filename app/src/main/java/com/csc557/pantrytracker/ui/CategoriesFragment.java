package com.csc557.pantrytracker.ui;

import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.data.CategoryDao;
import com.csc557.pantrytracker.model.Category;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/**
 * F7 Manage Categories: add, rename and delete categories.
 * A category still used by any item cannot be deleted (ON DELETE RESTRICT).
 * Owner: Member 4.
 */
public class CategoriesFragment extends Fragment {

    private CategoryDao categoryDao;
    private CategoryAdapter adapter;
    private TextView textCount;
    private RecyclerView recycler;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categories, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        categoryDao = new CategoryDao(requireContext());

        textCount = view.findViewById(R.id.text_categories_count);
        recycler = view.findViewById(R.id.recycler_categories);
        emptyState = view.findViewById(R.id.empty_state);
        ImageView emptyIcon = emptyState.findViewById(R.id.empty_icon);
        TextView emptyTitle = emptyState.findViewById(R.id.empty_title);
        TextView emptyBody = emptyState.findViewById(R.id.empty_body);
        emptyIcon.setImageResource(R.drawable.ic_category);
        emptyTitle.setText(R.string.empty_categories_title);
        emptyBody.setText(R.string.empty_categories_body);

        adapter = new CategoryAdapter(new CategoryAdapter.Listener() {
            @Override
            public void onRename(Category category) {
                showCategoryDialog(category);
            }

            @Override
            public void onDelete(Category category) {
                confirmDelete(category);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fab_add_category);
        fab.setOnClickListener(v -> showCategoryDialog(null));
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        List<Category> categories = categoryDao.getAllCategories();
        adapter.setCategories(categories);
        textCount.setText(getResources().getQuantityString(
                R.plurals.categories_count, categories.size(), categories.size()));
        boolean empty = categories.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    /** existing == null -> Add a category; otherwise Rename that category. */
    private void showCategoryDialog(@Nullable Category existing) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_category, null);
        TextInputLayout layoutName = dialogView.findViewById(R.id.layout_category_name);
        TextInputEditText editName = dialogView.findViewById(R.id.edit_category_name);
        if (existing != null) {
            editName.setText(existing.getName());
            editName.setSelection(existing.getName().length());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existing == null ? R.string.dlg_add_category : R.string.dlg_rename_category)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)   // listener set below, so errors keep the dialog open
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText() == null ? "" : editName.getText().toString().trim();
            if (name.isEmpty()) {
                layoutName.setError(getString(R.string.error_category_name));
                return;
            }
            try {
                if (existing == null) {
                    categoryDao.addCategory(name);
                    showSnackbar(getString(R.string.msg_category_added, name));
                } else {
                    categoryDao.renameCategory(existing.getId(), name);
                    showSnackbar(getString(R.string.msg_category_renamed, name));
                }
                dialog.dismiss();
                loadCategories();
            } catch (SQLiteConstraintException e) {
                // The UNIQUE rule on categories.name refused a duplicate.
                layoutName.setError(getString(R.string.error_category_exists));
            }
        }));
        dialog.show();
    }

    private void confirmDelete(Category category) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.dlg_delete_category_title, category.getName()))
                .setMessage(R.string.dlg_delete_category_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> deleteCategory(category))
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.status_expired));
    }

    private void deleteCategory(Category category) {
        try {
            categoryDao.deleteCategory(category.getId());
            loadCategories();
            showSnackbar(getString(R.string.msg_category_deleted, category.getName()));
        } catch (SQLiteConstraintException e) {
            // ON DELETE RESTRICT: at least one item still uses this category.
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(getString(R.string.dlg_cannot_delete_title, category.getName()))
                    .setMessage(R.string.dlg_cannot_delete_body)
                    .setPositiveButton(R.string.ok, null)
                    .show();
        }
    }

    private void showSnackbar(String message) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
        }
    }
}
