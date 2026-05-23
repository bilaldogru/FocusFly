package com.bilal.focusfly;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HangarActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        FocusFlyStore store = new FocusFlyStore(this);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(appBackground());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(42), dp(22), dp(28));
        scrollView.addView(root);

        root.addView(text("Hangar / Koleksiyon", 29, Color.WHITE, true));
        TextView subtitle = text("Ucus yaptikca acilan skinler, damgalar, kartpostallar ve rozetler.", 15, 0xCCFFFFFF, false);
        subtitle.setPadding(0, dp(8), 0, dp(16));
        root.addView(subtitle);

        for (CollectionItem item : store.getCollectionItems()) {
            LinearLayout card = card();
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView icon = text(item.isUnlocked ? "AÇIK" : "--", 16, item.isUnlocked ? 0xFFBFEEC8 : 0x99FFFFFF, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(rounded(item.isUnlocked ? 0x336A4BBC : 0x22FFFFFF, dp(18)));
            row.addView(icon, new LinearLayout.LayoutParams(dp(44), dp(44)));

            LinearLayout copy = new LinearLayout(this);
            copy.setOrientation(LinearLayout.VERTICAL);
            copy.setPadding(dp(14), 0, 0, 0);
            copy.addView(text(item.title, 18, Color.WHITE, true));
            copy.addView(text(item.type + " - " + (item.isUnlocked ? "Açıldı" : item.unlockCondition), 13, 0xCCFFFFFF, false));
            row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
            card.addView(row);
            root.addView(card, blockParams());
        }

        setContentView(scrollView);
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(18), dp(18), dp(18), dp(18));
        layout.setBackground(rounded(0x33FFFFFF, dp(24)));
        layout.setElevation(dp(8));
        return layout;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(sp);
        text.setTextColor(color);
        if (bold) {
            text.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return text;
    }

    private LinearLayout.LayoutParams blockParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(14), 0, 0);
        return params;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable appBackground() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF241336, 0xFF2A1745, 0xFF4B2E83});
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
