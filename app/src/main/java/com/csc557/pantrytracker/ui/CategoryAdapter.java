package com.csc557.pantrytracker.ui;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.model.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * Rows of the Manage Categories screen (item_category.xml). Owner: Member 4 (F7).
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface Listener {
        void onRename(Category category);
        void onDelete(Category category);
    }

    private final List<Category> categories = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setCategories(List<Category> newCategories) {
        categories.clear();
        categories.addAll(newCategories);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(categories.get(position));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final TextView textName;
        private final ImageButton btnRename;
        private final ImageButton btnDelete;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text_category_name);
            btnRename = itemView.findViewById(R.id.btn_rename_category);
            btnDelete = itemView.findViewById(R.id.btn_delete_category);
        }

        void bind(Category category) {
            Context context = itemView.getContext();
            textName.setText(category.getName());
            // Icon-only buttons need a description for screen readers.
            btnRename.setContentDescription(context.getString(R.string.cd_rename_named, category.getName()));
            btnDelete.setContentDescription(context.getString(R.string.cd_delete_named, category.getName()));
            btnRename.setOnClickListener(v -> listener.onRename(category));
            btnDelete.setOnClickListener(v -> listener.onDelete(category));
        }
    }
}
