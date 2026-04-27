package com.bilal.focusfly;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import com.google.maps.android.SphericalUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int MAX_FLIGHT_MINUTES = 180;

    private Polyline activeTrail;
    private List<LatLng> trailPoints = new ArrayList<>();
    private GoogleMap mMap;
    private Marker planeMarker;
    private LinearLayout flightDataPanel;
    private TextView tvRemainingKm, tvPassengerCount, tvTimer, tvMotivation;
    private EditText etFlightMinutes;
    private Button btnStartFlight;

    private final LatLng ISTANBUL = new LatLng(41.0082, 28.9784);
    private final LatLng ANKARA = new LatLng(39.9334, 32.8597);

    private CountDownTimer flightTimer;
    private boolean isFlying = false;

    // SÜPER GÜÇ: MOTİVASYON CÜMLELERİ
    private final String[] quotes = {
            "Başarı, her gün tekrarlanan küçük çabaların toplamıdır.",
            "Şu anki odaklanman, gelecekteki özgürlüğündür.",
            "Zorluklar seni durdurmak için değil, kim olduğunu göstermek için var.",
            "Uçuş modundasın. Dış dünyayı sustur, potansiyelini dinle.",
            "Ter dökmeden zirveye çıkılmaz. Odaklan ve kazan!",
            "Gelecekteki sen, şu anki sana teşekkür edecek."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTimer = findViewById(R.id.tvTimer);
        flightDataPanel = findViewById(R.id.flightDataPanel);
        tvRemainingKm = findViewById(R.id.tvRemainingKm);
        tvPassengerCount = findViewById(R.id.tvPassengerCount);
        etFlightMinutes = findViewById(R.id.etFlightMinutes);
        btnStartFlight = findViewById(R.id.btnStartFlight);
        tvMotivation = findViewById(R.id.tvMotivation);

        btnStartFlight.setEnabled(false);
        btnStartFlight.setText("HARİTA YÜKLENİYOR...");
        btnStartFlight.setBackgroundColor(Color.GRAY);
        btnStartFlight.setTextColor(Color.WHITE);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnStartFlight.setOnClickListener(v -> {
            if (isFlying) cancelFlight();
            else startFlight();
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Geçici olarak stili devre dışı bırakıyoruz (Sorun tespiti için)
        /*
        try {
            boolean success = mMap.setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_dark));
            if (!success) {
                android.util.Log.e("MAP", "Stil ayrıştırma başarısız oldu.");
            }
        } catch (Exception e) {
            android.util.Log.e("MAP", "Harita stili yüklenemedi: " + e.getMessage());
        }
        */

        mMap.addPolyline(new PolylineOptions()
                .add(ISTANBUL, ANKARA)
                .width(4)
                .color(Color.parseColor("#444444")));

        planeMarker = mMap.addMarker(new MarkerOptions()
                .position(ISTANBUL)
                .anchor(0.5f, 0.5f)
                .flat(true)
                .icon(getEmojiMarker("✈️")));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(40.5, 31.0), 6f));
        resetUI();
    }

    private void startFlight() {
        if (mMap == null) {
            Toast.makeText(this, "Harita yükleniyor, lütfen bekle.", Toast.LENGTH_SHORT).show();
            return;
        }

        long duration = getValidatedDurationMillis();
        if (duration <= 0) return;

        isFlying = true;
        etFlightMinutes.setEnabled(false);

        btnStartFlight.setText("MOTORLAR ÇALIŞIYOR...");
        btnStartFlight.setBackgroundColor(Color.GRAY);
        btnStartFlight.setEnabled(false);

        int randomIndex = (int) (Math.random() * quotes.length);
        tvMotivation.setText(quotes[randomIndex]);
        tvTimer.setTextColor(Color.parseColor("#00FFAA"));

        float initialBearing = (float) SphericalUtil.computeHeading(ISTANBUL, ANKARA);

        // BAŞLANGIÇ ANİMASYONU: Zoom 17 ile şehre çok daha fazla yaklaşıyoruz
        CameraPosition startPosition = new CameraPosition.Builder()
                .target(ISTANBUL)
                .zoom(17f)
                .tilt(65f) // 3D yatay açı
                .bearing(initialBearing)
                .build();

        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(startPosition), 3000, new GoogleMap.CancelableCallback() {
            @Override
            public void onFinish() {
                if (!isFlying) return;

                btnStartFlight.setEnabled(true);
                btnStartFlight.setText("İPTAL ET (ACİL İNİŞ)");
                btnStartFlight.setBackgroundColor(Color.parseColor("#FF3366"));
                btnStartFlight.setTextColor(Color.WHITE);

                flightDataPanel.setVisibility(View.VISIBLE);
                tvPassengerCount.setText(String.valueOf(120 + (int)(Math.random() * 80)));

                trailPoints.clear();
                trailPoints.add(ISTANBUL);
                if (activeTrail != null) activeTrail.remove();
                activeTrail = mMap.addPolyline(new PolylineOptions()
                        .width(12)
                        .color(Color.parseColor("#00FFAA"))
                        .geodesic(true));

                // AKIŞKANLIK VE OPTİMİZASYON SİHRİ: 50ms'de bir çalışır (Saniyede 20 kare)
                flightTimer = new CountDownTimer(duration, 50) {

                    int tickCount = 0; // İşlemciyi korumak için sayaç

                    @Override
                    public void onTick(long millisUntilFinished) {
                        tickCount++;

                        int m = (int) (millisUntilFinished / 1000) / 60;
                        int s = (int) (millisUntilFinished / 1000) % 60;
                        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", m, s));

                        float progress = 1f - ((float) millisUntilFinished / duration);

                        double currentLat = ISTANBUL.latitude + (ANKARA.latitude - ISTANBUL.latitude) * progress;
                        double currentLng = ISTANBUL.longitude + (ANKARA.longitude - ISTANBUL.longitude) * progress;
                        LatLng currentPos = new LatLng(currentLat, currentLng);

                        float bearing = (float) SphericalUtil.computeHeading(ISTANBUL, ANKARA);

                        // 1. Uçağı ve Kamerayı saniyede 20 kez (Akışkan) hareket ettir
                        if (planeMarker != null) {
                            planeMarker.setPosition(currentPos);
                            planeMarker.setRotation(bearing - 45f);
                        }

                        CameraPosition cameraPosition = new CameraPosition.Builder()
                                .target(currentPos)
                                .zoom(17f) // Daha yakın takip
                                .tilt(65f)
                                .bearing(bearing)
                                .build();
                        mMap.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

                        // 2. KASMA ÖNLEYİCİ: Ağır işlemleri sadece saniyede 1 kez yap (20 tick = 1 saniye)
                        if (tickCount % 20 == 0) {
                            trailPoints.add(currentPos);
                            activeTrail.setPoints(trailPoints);

                            long kalanMesafeMetre = (long) SphericalUtil.computeDistanceBetween(currentPos, ANKARA);
                            tvRemainingKm.setText(String.valueOf(kalanMesafeMetre / 1000) + " Km");
                        }
                    }

                    @Override
                    public void onFinish() {
                        flightTimer = null;
                        completeFlight();
                    }
                }.start();
            }

            @Override
            public void onCancel() {
                isFlying = false;
                resetUI();
            }
        });
    }

    private long getValidatedDurationMillis() {
        String minutesStr = etFlightMinutes.getText().toString().trim();

        if (minutesStr.isEmpty()) {
            showDurationError("Lütfen süre girin.");
            return -1;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(minutesStr);
        } catch (NumberFormatException e) {
            showDurationError("Lütfen geçerli bir dakika değeri girin.");
            return -1;
        }

        if (minutes <= 0) {
            showDurationError("Süre en az 1 dakika olmalı.");
            return -1;
        }

        if (minutes > MAX_FLIGHT_MINUTES) {
            showDurationError("Süre 180 dakikayı geçemez.");
            return -1;
        }

        etFlightMinutes.setError(null);
        return minutes * 60 * 1000L;
    }

    private void showDurationError(String message) {
        etFlightMinutes.setError(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void completeFlight() {
        isFlying = false;
        tvTimer.setText("00:00");
        tvTimer.setTextColor(Color.WHITE);
        tvMotivation.setText("Harika bir iş çıkardın! Şimdi dinlenme vakti.");
        if (planeMarker != null) planeMarker.setPosition(ANKARA);
        resetUI();
    }

    private void cancelFlight() {
        cancelActiveTimer();
        isFlying = false;
        tvTimer.setTextColor(Color.WHITE);
        tvMotivation.setText("Bazen acil iniş gerekir. Hazır olduğunda tekrar dene.");
        if (planeMarker != null) planeMarker.setPosition(ISTANBUL);
        if (mMap != null) {
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(40.5, 31.0), 6f));
        }
        resetUI();
    }

    private void resetUI() {
        isFlying = false;
        etFlightMinutes.setEnabled(true);
        etFlightMinutes.setError(null);
        btnStartFlight.setEnabled(mMap != null);
        btnStartFlight.setText("UÇUŞU BAŞLAT");
        btnStartFlight.setBackgroundColor(Color.parseColor("#00FFAA"));
        btnStartFlight.setTextColor(Color.parseColor("#000000"));
        flightDataPanel.setVisibility(View.GONE);
        tvTimer.setText("00:00");
        clearFlightArtifacts();
        if (mMap == null) {
            btnStartFlight.setText("HARİTA YÜKLENİYOR...");
            btnStartFlight.setBackgroundColor(Color.GRAY);
            btnStartFlight.setTextColor(Color.WHITE);
        }
    }

    private void clearFlightArtifacts() {
        if (activeTrail != null) {
            activeTrail.remove();
            activeTrail = null;
        }
        trailPoints.clear();
        tvRemainingKm.setText("--- Km");
        tvPassengerCount.setText("---");
    }

    private void cancelActiveTimer() {
        if (flightTimer != null) {
            flightTimer.cancel();
            flightTimer = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelActiveTimer();
        super.onDestroy();
    }

    private BitmapDescriptor getEmojiMarker(String emoji) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(100f);
        paint.setTextAlign(Paint.Align.CENTER);

        int width = (int) (paint.measureText(emoji) + 20);
        int height = (int) (-paint.ascent() + paint.descent() + 20);

        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawText(emoji, width / 2f, -paint.ascent() + 10, paint);

        return BitmapDescriptorFactory.fromBitmap(image);
    }
}
