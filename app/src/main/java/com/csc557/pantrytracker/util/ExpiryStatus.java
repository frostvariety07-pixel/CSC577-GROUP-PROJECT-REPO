package com.csc557.pantrytracker.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.csc557.pantrytracker.R;

/**
 * Decides an item's colour and label from its days left (calculated in SQL).
 *   daysLeft < 0                       -> red    "Expired 2 days ago"
 *   0 <= daysLeft <= EXPIRING_SOON_DAYS -> orange "Expires today" / "2 days left"
 *   daysLeft > EXPIRING_SOON_DAYS       -> green  "8 days left"
 * The colour is never shown alone: the text label always goes with it.
 */
public final class ExpiryStatus {

    private ExpiryStatus() {
    }

    @ColorRes
    public static int colorRes(int daysLeft) {
        if (daysLeft < 0) {
            return R.color.status_expired;
        } else if (daysLeft <= Constants.EXPIRING_SOON_DAYS) {
            return R.color.status_soon;
        } else {
            return R.color.status_fresh;
        }
    }

    @ColorRes
    public static int backgroundRes(int daysLeft) {
        if (daysLeft < 0) {
            return R.color.status_expired_bg;
        } else if (daysLeft <= Constants.EXPIRING_SOON_DAYS) {
            return R.color.status_soon_bg;
        } else {
            return R.color.status_fresh_bg;
        }
    }

    public static String label(Context context, int daysLeft) {
        if (daysLeft < 0) {
            int daysAgo = -daysLeft;
            return context.getResources().getQuantityString(R.plurals.expired_days_ago, daysAgo, daysAgo);
        } else if (daysLeft == 0) {
            return context.getString(R.string.expires_today);
        } else {
            return context.getResources().getQuantityString(R.plurals.days_left, daysLeft, daysLeft);
        }
    }

    /** Fills a badge TextView: label, text colour and tinted pill background. */
    public static void applyToBadge(TextView badge, int daysLeft) {
        Context context = badge.getContext();
        badge.setText(label(context, daysLeft));
        badge.setTextColor(ContextCompat.getColor(context, colorRes(daysLeft)));
        badge.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(context, backgroundRes(daysLeft))));
    }

    /** Colours the thin status bar on the left of an item card. */
    public static void applyToBar(View bar, int daysLeft) {
        bar.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(bar.getContext(), colorRes(daysLeft))));
    }
}
