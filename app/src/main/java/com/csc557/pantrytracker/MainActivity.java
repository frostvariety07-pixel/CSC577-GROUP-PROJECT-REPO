package com.csc557.pantrytracker;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.csc557.pantrytracker.ui.CategoriesFragment;
import com.csc557.pantrytracker.ui.ExpiringSoonFragment;
import com.csc557.pantrytracker.ui.PantryFragment;
import com.csc557.pantrytracker.ui.ShoppingListFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * The app's only launcher screen. It holds the bottom navigation bar and swaps
 * the Fragment above it when a tab is tapped. Owner: Member 1 (project leader).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Keep content clear of the status bar and the gesture bar.
        // CONSUMED stops the bottom navigation from adding the same padding a second time.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(menuItem -> {
            showScreen(menuItem.getItemId());
            return true;
        });

        // First launch: show the Pantry. After a rotation Android restores the open tab by itself.
        if (savedInstanceState == null) {
            showScreen(R.id.nav_pantry);
        }
    }

    // if/else instead of switch: R.id values are not constants in new Android Gradle versions.
    private void showScreen(int menuItemId) {
        Fragment fragment;
        if (menuItemId == R.id.nav_expiring) {
            fragment = new ExpiringSoonFragment();
        } else if (menuItemId == R.id.nav_shopping) {
            fragment = new ShoppingListFragment();
        } else if (menuItemId == R.id.nav_categories) {
            fragment = new CategoriesFragment();
        } else {
            fragment = new PantryFragment();
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
