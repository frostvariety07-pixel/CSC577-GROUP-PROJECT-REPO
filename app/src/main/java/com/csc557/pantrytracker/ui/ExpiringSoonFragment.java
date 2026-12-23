package com.csc557.pantrytracker.ui;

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

import com.csc557.pantrytracker.R;
import com.csc557.pantrytracker.data.ItemDao;
import com.csc557.pantrytracker.model.Item;
import com.csc557.pantrytracker.util.Constants;

import java.util.List;

/**
 * F6 View Expiring Soon: only in-stock items that have expired or expire within
 * EXPIRING_SOON_DAYS days. The filtering is done in SQL (WHERE), not in Java.
 * Owner: Member 1.
 */
public class ExpiringSoonFragment extends Fragment {

    private ItemDao itemDao;
    private ItemAdapter adapter;
    private RecyclerView recycler;
    private View emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expiring_soon, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        itemDao = new ItemDao(requireContext());

        TextView subtitle = view.findViewById(R.id.text_expiring_subtitle);
        int days = Constants.EXPIRING_SOON_DAYS;
        subtitle.setText(getResources().getQuantityString(R.plurals.expiring_subtitle, days, days));

        recycler = view.findViewById(R.id.recycler_expiring);
        emptyState = view.findViewById(R.id.empty_state);
        ImageView emptyIcon = emptyState.findViewById(R.id.empty_icon);
        TextView emptyTitle = emptyState.findViewById(R.id.empty_title);
        TextView emptyBody = emptyState.findViewById(R.id.empty_body);
        emptyIcon.setImageResource(R.drawable.ic_expiring);
        emptyTitle.setText(R.string.empty_expiring_title);
        emptyBody.setText(R.string.empty_expiring_body);

        // Tapping a card opens the same actions as on the Pantry screen.
        adapter = new ItemAdapter(item -> ItemActionsSheet.show(this, item, this::loadItems));
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        List<Item> items = itemDao.getExpiringSoonItems(Constants.EXPIRING_SOON_DAYS);
        adapter.setItems(items);
        boolean empty = items.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
