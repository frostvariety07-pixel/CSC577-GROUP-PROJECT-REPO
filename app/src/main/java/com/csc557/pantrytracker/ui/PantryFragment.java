package com.csc557.pantrytracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.csc557.pantrytracker.AddEditItemActivity;
import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.data.ItemDao;
import com.csc557.pantrytracker.model.Item;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * F1 View Pantry: in-stock items, nearest expiry first, with red / orange / green status.
 * Tapping a card opens the item actions sheet; the + button opens Add Item.
 * Owner: Member 1.
 */
public class PantryFragment extends Fragment {

    private ItemDao itemDao;
    private ItemAdapter adapter;
    private TextView textCount;
    private RecyclerView recycler;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pantry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        itemDao = new ItemDao(requireContext());

        textCount = view.findViewById(R.id.text_pantry_count);
        recycler = view.findViewById(R.id.recycler_pantry);
        emptyState = view.findViewById(R.id.empty_state);

        ImageView emptyIcon = emptyState.findViewById(R.id.empty_icon);
        TextView emptyTitle = emptyState.findViewById(R.id.empty_title);
        TextView emptyBody = emptyState.findViewById(R.id.empty_body);
        emptyIcon.setImageResource(R.drawable.ic_pantry);
        emptyTitle.setText(R.string.empty_pantry_title);
        emptyBody.setText(R.string.empty_pantry_body);

        adapter = new ItemAdapter(item -> ItemActionsSheet.show(this, item, this::loadItems));
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fab_add_item);
        fab.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddEditItemActivity.class)));
    }

    // onResume runs every time this screen comes back into view, e.g. after Add/Edit Item,
    // so changes made on other screens always show here.
    @Override
    public void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        List<Item> items = itemDao.getInStockItems();
        adapter.setItems(items);
        textCount.setText(getResources().getQuantityString(
                R.plurals.pantry_count, items.size(), items.size()));

        boolean empty = items.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
