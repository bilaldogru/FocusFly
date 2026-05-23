package com.bilal.focusfly;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final int[] contentIds = {
            R.id.contentHome,
            R.id.contentFlight,
            R.id.contentStats,
            R.id.contentGoals,
            R.id.contentProfile
    };

    private final int[] navIds = {
            R.id.navHome,
            R.id.navFlight,
            R.id.navStats,
            R.id.navGoals,
            R.id.navProfile
    };

    private final int[] iconIds = {
            R.id.iconHome,
            R.id.iconFlight,
            R.id.iconStats,
            R.id.iconGoals,
            R.id.iconProfile
    };

    private final int[] labelIds = {
            R.id.labelHome,
            R.id.labelFlight,
            R.id.labelStats,
            R.id.labelGoals,
            R.id.labelProfile
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindTabs();
        bindFlightLauncher(R.id.btnStartFocus);
        bindFlightLauncher(R.id.btnLaunchFlightFlow);
        View hamburger = findViewById(R.id.btnHamburger);
        if (hamburger != null) {
            hamburger.setOnClickListener(v -> showPremiumMenu());
        }
        bindTitleMotion();
        refreshDashboard();
        selectTab(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void bindTabs() {
        for (int index = 0; index < navIds.length; index++) {
            final int tabIndex = index;
            View tab = findViewById(navIds[index]);
            if (tab != null) {
                tab.setOnClickListener(v -> selectTab(tabIndex));
            }
        }
    }

    private void selectTab(int selectedIndex) {
        int activeColor = getColor(R.color.text_primary);
        int inactiveColor = getColor(R.color.text_muted);

        for (int index = 0; index < contentIds.length; index++) {
            View content = findViewById(contentIds[index]);
            View tab = findViewById(navIds[index]);
            ImageView icon = findViewById(iconIds[index]);
            TextView label = findViewById(labelIds[index]);
            boolean selected = index == selectedIndex;

            if (content != null) {
                content.setVisibility(selected ? View.VISIBLE : View.GONE);
            }
            if (tab != null) {
                if (selected) {
                    tab.setBackgroundResource(R.drawable.bg_nav_item_active);
                } else {
                    tab.setBackgroundColor(Color.TRANSPARENT);
                }
            }
            if (icon != null) {
                icon.setColorFilter(selected ? activeColor : inactiveColor);
            }
            if (label != null) {
                label.setTextColor(selected ? activeColor : inactiveColor);
            }
        }
    }

    private void bindFlightLauncher(int viewId) {
        View view = findViewById(viewId);
        if (view != null) {
            view.setOnClickListener(v -> openFlightPrep());
        }
    }

    private void openFlightPrep() {
        startActivity(new Intent(this, FlightPrepActivity.class));
    }

    private void refreshDashboard() {
        FocusFlyStore store = new FocusFlyStore(this);
        UserProgress progress = store.getProgress();
        List<FlightTicket> tickets = store.getTickets();
        int seedPoints = Math.max(0, progress.totalMiles);

        setText(R.id.tvHomePoints, String.valueOf(seedPoints));
        setText(R.id.tvHomeStreakChip, String.valueOf(progress.streak));
        setText(R.id.tvStatsTotalFocus, progress.totalFocusMinutes + " dk\nToplam odak");
        setText(R.id.tvStatsFlights, progress.completedFlights + "\nTamamlanan");
        setText(R.id.tvGoalsDaily, "Gunluk hedef\n" + Math.min(progress.totalFocusMinutes, 60) + " / 60 dk odak");
        setText(R.id.tvGoalsWeekly, "Haftalik hedef: " + Math.min(progress.completedFlights, 10) + " / 10 ucus tamamlandi.");
        setText(R.id.tvProfileThemeSummary, "Seviye " + progress.level + " pilot - " +
                progress.totalMiles + " mil - " + progress.totalXp + " XP");
        setText(R.id.tvProfileSettings, "Biletlerim: " + tickets.size() + " kayit - Hangar koleksiyonu aktif");
    }

    private void setText(int id, String value) {
        TextView textView = findViewById(id);
        if (textView != null) {
            textView.setText(value);
        }
    }

    private void bindTitleMotion() {
        TextView title = findViewById(R.id.tvHomeTitle);
        if (title == null) {
            return;
        }
        ObjectAnimator alpha = ObjectAnimator.ofFloat(title, View.ALPHA, 0.86f, 1f);
        alpha.setDuration(1900);
        alpha.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setRepeatMode(ValueAnimator.REVERSE);
        alpha.setInterpolator(new AccelerateDecelerateInterpolator());
        alpha.start();

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(title, View.SCALE_X, 0.992f, 1.008f);
        scaleX.setDuration(1900);
        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleX.setRepeatMode(ValueAnimator.REVERSE);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleX.start();

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(title, View.SCALE_Y, 0.992f, 1.008f);
        scaleY.setDuration(1900);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatMode(ValueAnimator.REVERSE);
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.start();
    }

    private String statusLabel(String status) {
        if (FlightTicket.STATUS_COMPLETED.equals(status)) {
            return "Tamamlandi";
        }
        if (FlightTicket.STATUS_EMERGENCY.equals(status)) {
            return "Acil inis";
        }
        return "Devam ediyor";
    }

    private void showPremiumMenu() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(dp(22), dp(22), dp(22), dp(18));
        menu.setBackground(rounded(0xF2241336, dp(28)));

        TextView title = menuText("Bilal", 22, true);
        menu.addView(title);
        TextView subtitle = menuText("FocusFly kokpit menusu", 13, false);
        subtitle.setTextColor(0xCCDCCEF9);
        subtitle.setPadding(0, dp(4), 0, dp(12));
        menu.addView(subtitle);

        AlertDialog dialog = new AlertDialog.Builder(this).setView(menu).create();
        addMenuItem(menu, "Ana Sayfa", () -> selectAndClose(dialog, 0));
        addMenuItem(menu, "Ucus Hazirligi", () -> {
            dialog.dismiss();
            openFlightPrep();
        });
        addMenuItem(menu, "Biletlerim", () -> {
            dialog.dismiss();
            startActivity(new Intent(this, TicketsActivity.class));
        });
        addMenuItem(menu, "Hangar / Koleksiyon", () -> {
            dialog.dismiss();
            startActivity(new Intent(this, HangarActivity.class));
        });
        addMenuItem(menu, "Istatistikler", () -> selectAndClose(dialog, 2));
        addMenuItem(menu, "Hedefler", () -> selectAndClose(dialog, 3));
        addMenuItem(menu, "Profil", () -> selectAndClose(dialog, 4));
        addMenuItem(menu, "Gunluk Gorevler", () -> selectAndClose(dialog, 3));
        addMenuItem(menu, "Ayarlar", () -> showPlaceholder(dialog, "Ayarlar yakinda detaylanacak."));
        addMenuItem(menu, "Tema Secimi", () -> showPlaceholder(dialog, "Mor premium tema aktif."));
        addMenuItem(menu, "Yardim / Hakkinda", () -> showPlaceholder(dialog, "FocusFly odagini bir ucus deneyimine donusturur."));

        dialog.setOnShowListener(d -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
        });
        dialog.show();
    }

    private void addMenuItem(LinearLayout menu, String label, Runnable action) {
        TextView item = menuText(label, 16, false);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(16), 0, dp(16), 0);
        item.setBackground(rounded(0x24FFFFFF, dp(20)));
        item.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(48));
        params.setMargins(0, dp(8), 0, 0);
        menu.addView(item, params);
    }

    private TextView menuText(String value, int sp, boolean bold) {
        TextView textView = new TextView(this);
        textView.setText(value);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(sp);
        if (bold) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    private void selectAndClose(AlertDialog dialog, int tab) {
        dialog.dismiss();
        selectTab(tab);
    }

    private void showPlaceholder(AlertDialog dialog, String message) {
        dialog.dismiss();
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
