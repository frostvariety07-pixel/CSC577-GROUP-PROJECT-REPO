package com.csc557.pantrytracker.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.model.Item;
import com.csc557.pantrytracker.util.DateUtils;
import com.csc557.pantrytracker.util.ExpiryStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows items as glass cards (item_pantry.xml). Used by View Pantry (F1) and
 * View Expiring Soon (F6). Owner: Member 1.
 */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Item item);
    }

    private final List<Item> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public ItemAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    /** Replaces the whole list. The list is already filtered and sorted by SQL. */
    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<Item> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pantry, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {
        private final View statusBar;
        private final TextView textName;
        private final TextView textBadge;
        private final TextView textDetails;
        private final TextView textStorage;
        private final TextView textExpiry;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            statusBar = itemView.findViewById(R.id.view_status_bar);
            textName = itemView.findViewById(R.id.text_item_name);
            textBadge = itemView.findViewById(R.id.text_badge);
            textDetails = itemView.findViewById(R.id.text_item_details);
            textStorage = itemView.findViewById(R.id.text_storage);
            textExpiry = itemView.findViewById(R.id.text_expiry);
        }

        void bind(Item item) {
            Context context = itemView.getContext();
            String unit = item.getUnit() == null ? "" : item.getUnit();

            textName.setText(item.getName());
            textDetails.setText(context.getString(R.string.item_details,
                    item.getCategoryName(), item.getQuantity(), unit).trim());
            textStorage.setText(item.getStorage());
            textExpiry.setText(context.getString(R.string.expiry_on,
                    DateUtils.toDisplayDate(item.getExpiryDate())));

            // Red / orange / green, always with a text label beside the colour.
            ExpiryStatus.applyToBar(statusBar, item.getDaysLeft());
            ExpiryStatus.applyToBadge(textBadge, item.getDaysLeft());

            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }
}
