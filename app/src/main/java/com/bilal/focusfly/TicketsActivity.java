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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TicketsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        FocusFlyStore store = new FocusFlyStore(this);
        List<FlightTicket> tickets = store.getTickets();

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackground(appBackground());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(42), dp(22), dp(28));
        scrollView.addView(root);

        root.addView(text("Biletlerim", 30, Color.WHITE, true));
        TextView subtitle = text("Tamamlanan ucuslar, acil inisler ve kazandigin oduller burada saklanir.", 15, 0xCCFFFFFF, false);
        subtitle.setPadding(0, dp(8), 0, dp(16));
        root.addView(subtitle);

        if (tickets.isEmpty()) {
            LinearLayout empty = card();
            empty.addView(text("Henuz bilet yok", 20, Color.WHITE, true));
            TextView note = text("Ilk odak ucusunu baslatinca boarding pass arsivin burada gorunecek.", 14, 0xCCFFFFFF, false);
            note.setPadding(0, dp(8), 0, 0);
            empty.addView(note);
            root.addView(empty, blockParams());
        }

        for (FlightTicket ticket : tickets) {
            LinearLayout card = ticketCard(ticket);
            root.addView(card, blockParams());
        }

        setContentView(scrollView);
    }

    private LinearLayout ticketCard(FlightTicket ticket) {
        LinearLayout card = card();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView number = text(ticket.flightNo, 20, Color.WHITE, true);
        row.addView(number, new LinearLayout.LayoutParams(0, -2, 1));

        TextView status = text(statusLabel(ticket.status), 12, statusColor(ticket.status), true);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(12), dp(6), dp(12), dp(6));
        status.setBackground(rounded(0x22FFFFFF, dp(14)));
        row.addView(status);
        card.addView(row);

        TextView detail = text(
                formatDate(ticket.dateTime) + "\n" +
                        ticket.departure + " -> " + ticket.destination + "\n" +
                        ticket.durationMinutes + " dk / Koltuk " + ticket.seatNo + " / " + ticket.seatClass + "\n" +
                        ticket.earnedMiles + " mil / " + ticket.earnedXp + " XP",
                15, 0xE6FFFFFF, false);
        detail.setPadding(0, dp(12), 0, 0);
        card.addView(detail);

        TextView pass = text("BOARDING PASS  " + ticket.focusMode + "  QR: FF ||| || |", 12, 0xFFDCCEF9, false);
        pass.setTypeface(Typeface.MONOSPACE);
        pass.setPadding(0, dp(12), 0, 0);
        card.addView(pass);
        return card;
    }

    private String statusLabel(String status) {
        if (FlightTicket.STATUS_COMPLETED.equals(status)) {
            return "Tamamlandı";
        }
        if (FlightTicket.STATUS_EMERGENCY.equals(status)) {
            return "Acil iniş";
        }
        return "Devam ediyor";
    }

    private int statusColor(String status) {
        if (FlightTicket.STATUS_COMPLETED.equals(status)) {
            return 0xFFBFEEC8;
        }
        if (FlightTicket.STATUS_EMERGENCY.equals(status)) {
            return 0xFFFFA7B8;
        }
        return 0xFFDCCEF9;
    }

    private String formatDate(long millis) {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date(millis));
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
