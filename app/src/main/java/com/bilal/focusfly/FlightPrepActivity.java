package com.bilal.focusfly;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class FlightPrepActivity extends AppCompatActivity {
    public static final String EXTRA_TICKET_ID = "extra_ticket_id";
    public static final String EXTRA_DURATION_MINUTES = "extra_duration_minutes";
    public static final String EXTRA_FOCUS_MODE = "extra_focus_mode";
    public static final String EXTRA_SEAT_NO = "extra_seat_no";
    public static final String EXTRA_SEAT_CLASS = "extra_seat_class";

    private final Set<String> occupiedSeats = new HashSet<>();
    private FocusFlyStore store;
    private LinearLayout durationRow;
    private LinearLayout modeRow;
    private GridLayout seatGrid;
    private TextView boardingPass;
    private int selectedDuration = 25;
    private String selectedMode = "Ders Çalışma";
    private String selectedSeat = "";
    private String selectedSeatClass = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new FocusFlyStore(this);
        occupiedSeats.add("1B");
        occupiedSeats.add("2C");
        occupiedSeats.add("3A");
        occupiedSeats.add("4D");
        buildUi();
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(appBackground());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(40), dp(22), dp(28));
        scrollView.addView(root, new ScrollView.LayoutParams(-1, -2));

        TextView overline = text("FOCUSFLY BOARDING", 12, 0xFFDCCEF9, true);
        overline.setLetterSpacing(0.08f);
        root.addView(overline);

        TextView title = text("Uçuş Hazırlığı", 30, Color.WHITE, true);
        title.setPadding(0, dp(8), 0, 0);
        root.addView(title);

        TextView subtitle = text("Koltuğunu seç, biletini al ve odak uçuşuna sakin bir kalkış yap.", 15, 0xCCFFFFFF, false);
        subtitle.setPadding(0, dp(8), 0, dp(22));
        root.addView(subtitle);

        durationRow = new LinearLayout(this);
        durationRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(section("Odak süresi", durationRow));
        for (int minutes : new int[]{15, 25, 45, 60}) {
            Button button = chip(minutes + " dk", selectedDuration == minutes);
            button.setOnClickListener(v -> {
                selectedDuration = minutes;
                refreshChips();
                updateBoardingPass();
            });
            durationRow.addView(button, chipParams());
        }

        modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(section("Odak modu", modeRow));
        for (String mode : new String[]{"Ders Çalışma", "Kodlama", "Kitap", "Genel Odak"}) {
            Button button = chip(mode, selectedMode.equals(mode));
            button.setOnClickListener(v -> {
                selectedMode = mode;
                refreshChips();
                updateBoardingPass();
            });
            modeRow.addView(button, chipParams());
        }

        LinearLayout routeCard = card();
        routeCard.addView(text("IST  ->  ANK", 28, Color.WHITE, true));
        TextView routeMeta = text("İstanbul kalkış - Ankara varış - 352 km rota", 14, 0xCCFFFFFF, false);
        routeMeta.setPadding(0, dp(8), 0, 0);
        routeCard.addView(routeMeta);
        root.addView(routeCard, blockParams());

        seatGrid = new GridLayout(this);
        seatGrid.setColumnCount(4);
        root.addView(section("Koltuk seçimi", seatGrid));
        buildSeatGrid();

        boardingPass = text("", 15, 0xFF241336, false);
        boardingPass.setTypeface(Typeface.MONOSPACE);
        LinearLayout passCard = lightCard();
        passCard.addView(boardingPass);
        root.addView(passCard, blockParams());
        updateBoardingPass();

        Button start = primaryButton("Uçuşu Başlat");
        start.setOnClickListener(v -> startFlight());
        root.addView(start, blockParams());

        setContentView(scrollView);
    }

    private LinearLayout section(String title, View content) {
        LinearLayout wrapper = card();
        TextView label = text(title, 16, Color.WHITE, true);
        label.setPadding(0, 0, 0, dp(14));
        wrapper.addView(label);
        wrapper.addView(content);
        LinearLayout.LayoutParams params = blockParams();
        wrapper.setLayoutParams(params);
        return wrapper;
    }

    private void buildSeatGrid() {
        seatGrid.removeAllViews();
        String[] cols = {"A", "B", "C", "D"};
        for (int row = 1; row <= 4; row++) {
            for (String col : cols) {
                String seat = row + col;
                boolean occupied = occupiedSeats.contains(seat);
                boolean selected = seat.equals(selectedSeat);
                Button button = chip(seat, selected);
                button.setEnabled(!occupied);
                button.setAlpha(occupied ? 0.36f : 1f);
                if (occupied) {
                    button.setText(seat + "\nDolu");
                }
                button.setOnClickListener(v -> {
                    selectedSeat = seat;
                    selectedSeatClass = resolveSeatClass(seat);
                    buildSeatGrid();
                    updateBoardingPass();
                });
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = dp(74);
                params.height = dp(54);
                params.setMargins(0, 0, dp(8), dp(8));
                seatGrid.addView(button, params);
            }
        }
    }

    private String resolveSeatClass(String seat) {
        if (seat.startsWith("1")) {
            return "Premium";
        }
        if (seat.endsWith("A") || seat.endsWith("D")) {
            return "Cam Kenarı";
        }
        if (seat.endsWith("B") || seat.endsWith("C")) {
            return "Koridor";
        }
        return "Standart";
    }

    private void updateBoardingPass() {
        String now = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
        String seat = selectedSeat.isEmpty() ? "Secilmedi" : selectedSeat + " / " + selectedSeatClass;
        int miles = store.estimateMiles(selectedDuration, selectedSeatClass, true);
        int xp = store.estimateXp(selectedDuration, selectedSeatClass, true);
        boardingPass.setText(
                "BOARDING PASS\n" +
                        "Yolcu: Bilal\n" +
                        "Tarih: " + now + "\n" +
                        "Rota: IST -> ANK\n" +
                        "Mod: " + selectedMode + "\n" +
                        "Süre: " + selectedDuration + " dk\n" +
                        "Koltuk: " + seat + "\n" +
                        "Ödül: " + miles + " mil / " + xp + " XP\n" +
                        "QR: FF || ||| | || |||");
    }

    private void refreshChips() {
        buildUi();
    }

    private void startFlight() {
        if (selectedSeat.isEmpty()) {
            Toast.makeText(this, "Lütfen önce boş bir koltuk seç.", Toast.LENGTH_SHORT).show();
            return;
        }
        FlightTicket ticket = store.createBoardingPass(selectedDuration, selectedMode, selectedSeat,
                selectedSeatClass, "Istanbul", "Ankara");
        Intent intent = new Intent(this, FlightActivity.class);
        intent.putExtra(EXTRA_TICKET_ID, ticket.id);
        intent.putExtra(EXTRA_DURATION_MINUTES, selectedDuration);
        intent.putExtra(EXTRA_FOCUS_MODE, selectedMode);
        intent.putExtra(EXTRA_SEAT_NO, selectedSeat);
        intent.putExtra(EXTRA_SEAT_CLASS, selectedSeatClass);
        startActivity(intent);
        finish();
    }

    private Button chip(String label, boolean selected) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(13);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(selected ? Color.WHITE : 0xFFDCCEF9);
        button.setBackground(rounded(selected ? 0xFF6A4BBC : 0x33241336, dp(22)));
        button.setMinHeight(0);
        button.setMinWidth(0);
        button.setPadding(dp(10), 0, dp(10), 0);
        return button;
    }

    private Button primaryButton(String label) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(label);
        button.setTextSize(17);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(Color.WHITE);
        button.setBackground(rounded(0xFF6A4BBC, dp(28)));
        button.setMinHeight(dp(58));
        return button;
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(18), dp(18), dp(18), dp(18));
        layout.setBackground(rounded(0x3DFFFFFF, dp(24)));
        layout.setElevation(dp(8));
        return layout;
    }

    private LinearLayout lightCard() {
        LinearLayout layout = card();
        layout.setBackground(rounded(0xFFEFE8FF, dp(24)));
        return layout;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(sp);
        text.setTextColor(color);
        text.setLineSpacing(dp(2), 1f);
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

    private LinearLayout.LayoutParams chipParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(46), 1);
        params.setMargins(0, 0, dp(8), 0);
        return params;
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable appBackground() {
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF241336, 0xFF2A1745, 0xFF4B2E83});
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
