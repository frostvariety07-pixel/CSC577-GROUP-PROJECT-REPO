package com.csc557.pantrytracker.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.csc557.pantrytracker.AddEditItemActivity;
import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.data.ItemDao;
import com.csc557.pantrytracker.data.ShoppingListDao;
import com.csc557.pantrytracker.model.Item;
import com.csc557.pantrytracker.util.Constants;
import com.csc557.pantrytracker.util.DateUtils;
import com.csc557.pantrytracker.util.ExpiryStatus;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/**
 * The bottom sheet that opens when an item card is tapped:
 *   Edit (F3, opens the form)  ·  Mark as Used / Discarded (F5)  ·  Delete (F4)
 * Owner: Member 3 (F4, F5).
 *
 * onChanged is run after the database changes, so the screen that opened the sheet reloads its list.
 */
public final class ItemActionsSheet {

    private ItemActionsSheet() {
    }

    public static void show(Fragment fragment, Item item, Runnable onChanged) {
        Context context = fragment.requireContext();
        BottomSheetDialog sheet = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_item_actions, null);
        sheet.setContentView(view);

        String unit = item.getUnit() == null ? "" : item.getUnit();
        TextView title = view.findViewById(R.id.text_sheet_title);
        TextView badge = view.findViewById(R.id.text_sheet_badge);
        TextView details = view.findViewById(R.id.text_sheet_details);
        title.setText(item.getName());
        ExpiryStatus.applyToBadge(badge, item.getDaysLeft());
        details.setText(context.getString(R.string.sheet_details,
                item.getCategoryName(), item.getQuantity(), unit, item.getStorage(),
                DateUtils.toDisplayDate(item.getExpiryDate())));

        // F3 Update Item: open the form in Edit mode with this item's id.
        view.findViewById(R.id.action_edit).setOnClickListener(v -> {
            sheet.dismiss();
            Intent intent = new Intent(context, AddEditItemActivity.class);
            intent.putExtra(Constants.EXTRA_ITEM_ID, item.getId());
            fragment.startActivity(intent);
        });

        // F5 Mark as Used / Discarded
        view.findViewById(R.id.action_mark_used).setOnClickListener(v -> {
            sheet.dismiss();
            markAsUsed(fragment, context, item, onChanged);
        });
        view.findViewById(R.id.action_mark_discarded).setOnClickListener(v -> {
            sheet.dismiss();
            new ItemDao(context).updateStatus(item.getId(), Constants.STATUS_DISCARDED);
            onChanged.run();
            showSnackbar(fragment, context.getString(R.string.msg_marked_discarded, item.getName()));
        });

        // F4 Delete Item
        view.findViewById(R.id.action_delete).setOnClickListener(v -> {
            sheet.dismiss();
            confirmDelete(fragment, context, item, onChanged);
        });

        sheet.show();
    }

    // ---------- F5: the record stays (status = USED), then offer to add it to the shopping list ----------
    private static void markAsUsed(Fragment fragment, Context context, Item item, Runnable onChanged) {
        new ItemDao(context).updateStatus(item.getId(), Constants.STATUS_USED);
        onChanged.run();

        new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.dlg_add_to_list_title, item.getName()))
                .setMessage(R.string.dlg_add_to_list_body)
                .setNegativeButton(R.string.no, (dialog, which) ->
                        showSnackbar(fragment, context.getString(R.string.msg_marked_used, item.getName())))
                .setPositiveButton(R.string.add, (dialog, which) -> {
                    new ShoppingListDao(context).addEntry(item.getName(), 1, item.getId());
                    showSnackbar(fragment, context.getString(R.string.msg_added_to_list, item.getName()));
                })
                .show();
    }

    // ---------- F4: always confirm before deleting ----------
    private static void confirmDelete(Fragment fragment, Context context, Item item, Runnable onChanged) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(context.getString(R.string.dlg_delete_item_title, item.getName()))
                .setMessage(R.string.dlg_delete_item_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, which) -> {
                    new ItemDao(context).deleteItem(item.getId());
                    onChanged.run();
                    showSnackbar(fragment, context.getString(R.string.msg_item_deleted, item.getName()));
                })
                .show();
        // Show the destructive button in red.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(context, R.color.status_expired));
    }

    private static void showSnackbar(Fragment fragment, String message) {
        View root = fragment.getView();   // null if the user already left this screen
        if (root != null) {
            Snackbar.make(root, message, Snackbar.LENGTH_SHORT).show();
        }
    }
}
