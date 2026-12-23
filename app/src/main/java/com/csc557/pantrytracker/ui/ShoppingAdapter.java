package com.csc557.pantrytracker.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.model.ShoppingEntry;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Rows of the Shopping List (item_shopping.xml). Owner: Member 4 (F8).
 */
public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.EntryViewHolder> {

    public interface Listener {
        void onBoughtChanged(ShoppingEntry entry, boolean bought);
        void onDelete(ShoppingEntry entry);
    }

    private final List<ShoppingEntry> entries = new ArrayList<>();
    private final Listener listener;

    public ShoppingAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setEntries(List<ShoppingEntry> newEntries) {
        entries.clear();
        entries.addAll(newEntries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        holder.bind(entries.get(position));
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    class EntryViewHolder extends RecyclerView.ViewHolder {
        private final MaterialCheckBox checkBought;
        private final TextView textFromPantry;
        private final TextView textQty;
        private final ImageButton btnDelete;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBought = itemView.findViewById(R.id.check_bought);
            textFromPantry = itemView.findViewById(R.id.text_from_pantry);
            textQty = itemView.findViewById(R.id.text_entry_qty);
            btnDelete = itemView.findViewById(R.id.btn_delete_entry);
        }

        void bind(ShoppingEntry entry) {
            Context context = itemView.getContext();
            boolean bought = entry.isBought();

            // Remove the old listener first: setChecked() below must not count as a user tap.
            checkBought.setOnCheckedChangeListener(null);
            checkBought.setText(entry.getItemName());
            checkBought.setChecked(bought);
            checkBought.setOnCheckedChangeListener((button, isChecked) ->
                    listener.onBoughtChanged(entry, isChecked));

            // Bought entries are crossed out and shown in the quieter text colour.
            int flags = checkBought.getPaintFlags();
            checkBought.setPaintFlags(bought
                    ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                    : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            checkBought.setTextColor(ContextCompat.getColor(context,
                    bought ? R.color.text_secondary : R.color.text_primary));

            textQty.setText(context.getString(R.string.qty_format, entry.getQuantity()));
            // Entries added by Mark as Used keep a link to the pantry item.
            textFromPantry.setVisibility(entry.getItemId() != null ? View.VISIBLE : View.GONE);

            btnDelete.setContentDescription(context.getString(R.string.cd_delete_named, entry.getItemName()));
            btnDelete.setOnClickListener(v -> listener.onDelete(entry));
        }
    }
}
