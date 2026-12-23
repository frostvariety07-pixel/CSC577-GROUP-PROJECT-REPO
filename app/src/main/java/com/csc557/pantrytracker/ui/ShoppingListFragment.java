package com.csc557.pantrytracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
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
import com.csc557.pantrytracker.data.ShoppingListDao;
import com.csc557.pantrytracker.model.ShoppingEntry;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/**
 * F8 Manage Shopping List: add entries by hand, tick them as bought,
 * delete one entry, or clear every bought entry at once.
 * Owner: Member 4.
 */
public class ShoppingListFragment extends Fragment {

    private ShoppingListDao shoppingDao;
    private ShoppingAdapter adapter;
    private TextView textSummary;
    private RecyclerView recycler;
    private View emptyState;
    private TextInputLayout layoutName;
    private TextInputLayout layoutQty;
    private TextInputEditText editName;
    private TextInputEditText editQty;
    private int boughtCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shopping_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        shoppingDao = new ShoppingListDao(requireContext());

        textSummary = view.findViewById(R.id.text_shopping_summary);
        recycler = view.findViewById(R.id.recycler_shopping);
        emptyState = view.findViewById(R.id.empty_state);
        layoutName = view.findViewById(R.id.layout_entry_name);
        layoutQty = view.findViewById(R.id.layout_entry_qty);
        editName = view.findViewById(R.id.edit_entry_name);
        editQty = view.findViewById(R.id.edit_entry_qty);
        MaterialButton btnAdd = view.findViewById(R.id.btn_add_entry);
        MaterialButton btnClear = view.findViewById(R.id.btn_clear_bought);

        ImageView emptyIcon = emptyState.findViewById(R.id.empty_icon);
        TextView emptyTitle = emptyState.findViewById(R.id.empty_title);
        TextView emptyBody = emptyState.findViewById(R.id.empty_body);
        emptyIcon.setImageResource(R.drawable.ic_shopping);
        emptyTitle.setText(R.string.empty_shopping_title);
        emptyBody.setText(R.string.empty_shopping_body);

        adapter = new ShoppingAdapter(new ShoppingAdapter.Listener() {
            @Override
            public void onBoughtChanged(ShoppingEntry entry, boolean bought) {
                shoppingDao.setBought(entry.getId(), bought);
                // post(): reload after the tap finishes, so the list is not changed mid-click.
                recycler.post(() -> loadEntries());
            }

            @Override
            public void onDelete(ShoppingEntry entry) {
                confirmDelete(entry);
            }
        });
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addEntry());
        editName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addEntry();
                return true;
            }
            return false;
        });
        btnClear.setOnClickListener(v -> confirmClearBought());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadEntries();
    }

    private void loadEntries() {
        List<ShoppingEntry> entries = shoppingDao.getAllEntries();
        adapter.setEntries(entries);

        boughtCount = 0;
        for (ShoppingEntry entry : entries) {
            if (entry.isBought()) {
                boughtCount++;
            }
        }
        int toBuy = entries.size() - boughtCount;
        textSummary.setText(getString(R.string.shopping_summary, toBuy, boughtCount));

        boolean empty = entries.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void addEntry() {
        layoutName.setError(null);
        layoutQty.setError(null);

        String name = editName.getText() == null ? "" : editName.getText().toString().trim();
        String qtyText = editQty.getText() == null ? "" : editQty.getText().toString().trim();
        int quantity;
        try {
            quantity = qtyText.isEmpty() ? 1 : Integer.parseInt(qtyText);
        } catch (NumberFormatException e) {
            quantity = 0;
        }

        if (name.isEmpty()) {
            layoutName.setError(getString(R.string.error_entry_name));
            return;
        }
        if (quantity < 1) {
            layoutQty.setError(getString(R.string.error_entry_qty));
            return;
        }

        shoppingDao.addEntry(name, quantity, null);   // null item_id: typed by hand
        editName.setText("");
        editQty.setText("1");
        loadEntries();
        showSnackbar(getString(R.string.msg_entry_added, name));
    }

    private void confirmDelete(ShoppingEntry entry) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.dlg_delete_entry_title, entry.getItemName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.remove, (d, which) -> {
                    shoppingDao.deleteEntry(entry.getId());
                    loadEntries();
                    showSnackbar(getString(R.string.msg_entry_deleted, entry.getItemName()));
                })
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.status_expired));
    }

    private void confirmClearBought() {
        if (boughtCount == 0) {
            showSnackbar(getString(R.string.msg_nothing_to_clear));
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dlg_clear_bought_title)
                .setMessage(getResources().getQuantityString(
                        R.plurals.dlg_clear_bought_body, boughtCount, boughtCount))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.clear, (d, which) -> {
                    int removed = shoppingDao.clearBought();
                    loadEntries();
                    showSnackbar(getResources().getQuantityString(R.plurals.msg_cleared, removed, removed));
                })
                .show();
    }

    private void showSnackbar(String message) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
        }
    }
}
