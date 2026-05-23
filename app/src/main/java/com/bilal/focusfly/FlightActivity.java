package com.bilal.focusfly;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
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

public class FlightActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int MAX_FLIGHT_MINUTES = 180;

    private final LatLng istanbul = new LatLng(41.0082, 28.9784);
    private final LatLng ankara = new LatLng(39.9334, 32.8597);
    private final List<LatLng> trailPoints = new ArrayList<>();

    private Polyline activeTrail;
    private GoogleMap map;
    private Marker planeMarker;
    private LinearLayout flightDataPanel;
    private TextView tvRemainingKm;
    private TextView tvRewardPreview;
    private TextView tvTimer;
    private EditText etFlightMinutes;
    private Button btnStartFlight;
    private CountDownTimer flightTimer;
    private String[] quotes = new String[0];
    private boolean isFlying = false;
    private FocusFlyStore store;
    private String activeTicketId;
    private String focusMode = "Ders Çalışma";
    private String seatNo = "";
    private String seatClass = "Standart";
    private int activeDurationMinutes = 25;
    private int passengerTarget = 140;
    private LatLng smoothedCameraTarget;
    private float smoothedCameraBearing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flight);

        store = new FocusFlyStore(this);
        quotes = getResources().getStringArray(R.array.flight_quotes);
        readPrepExtras();

        tvTimer = findViewById(R.id.tvTimer);
        flightDataPanel = findViewById(R.id.flightDataPanel);
        tvRemainingKm = findViewById(R.id.tvRemainingKm);
        tvRewardPreview = findViewById(R.id.tvRewardPreview);
        etFlightMinutes = findViewById(R.id.etFlightMinutes);
        btnStartFlight = findViewById(R.id.btnStartFlight);
        etFlightMinutes.setText(String.valueOf(activeDurationMinutes));
        updateTopFlightInfo();

        btnStartFlight.setEnabled(false);
        btnStartFlight.setText(R.string.flight_map_loading);
        btnStartFlight.setBackgroundColor(Color.GRAY);
        btnStartFlight.setTextColor(Color.WHITE);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnStartFlight.setOnClickListener(v -> {
            if (isFlying) {
                cancelFlight();
            } else {
                startFlight();
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;
        try {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_dark));
        } catch (Exception ignored) {
        }

        planeMarker = map.addMarker(new MarkerOptions()
                .position(istanbul)
                .anchor(0.5f, 0.5f)
                .flat(true)
                .zIndex(3f)
                .icon(getPlaneMarker()));

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(40.5, 31.0), 6f));
        resetUI();
        if (activeTicketId != null) {
            btnStartFlight.postDelayed(this::startFlight, 500);
        }
    }

    private void startFlight() {
        if (map == null) {
            Toast.makeText(this, R.string.flight_wait_for_map, Toast.LENGTH_SHORT).show();
            return;
        }

        long duration = getValidatedDurationMillis();
        if (duration <= 0) {
            return;
        }
        ensureActiveTicket();

        isFlying = true;
        etFlightMinutes.setEnabled(false);
        etFlightMinutes.setVisibility(View.GONE);

        btnStartFlight.setText(R.string.flight_engines_starting);
        btnStartFlight.setBackgroundColor(Color.GRAY);
        btnStartFlight.setEnabled(false);

        tvTimer.setTextColor(getColor(R.color.accent_teal));

        float initialBearing = (float) SphericalUtil.computeHeading(istanbul, ankara);
        CameraPosition startPosition = new CameraPosition.Builder()
                .target(istanbul)
                .zoom(13.25f)
                .tilt(60f)
                .bearing(initialBearing)
                .build();

        map.animateCamera(CameraUpdateFactory.newCameraPosition(startPosition), 3000,
                new GoogleMap.CancelableCallback() {
                    @Override
                    public void onFinish() {
                        if (!isFlying) {
                            return;
                        }

                        btnStartFlight.setEnabled(true);
                        btnStartFlight.setText(R.string.flight_cancel_button);
                        btnStartFlight.setBackgroundColor(getColor(R.color.danger_pink));
                        btnStartFlight.setTextColor(Color.WHITE);

                        flightDataPanel.setVisibility(View.VISIBLE);
                        FlightTicket ticket = store.findTicket(activeTicketId);
                        passengerTarget = ticket != null ? ticket.passengers : 120 + (int) (Math.random() * 80);
                        tvRewardPreview.setText(store.estimateMiles(activeDurationMinutes, seatClass, true)
                                + " token");

                        trailPoints.clear();
                        trailPoints.add(istanbul);
                        if (activeTrail != null) {
                            activeTrail.remove();
                        }
                        activeTrail = map.addPolyline(new PolylineOptions()
                                .width(10)
                                .color(getColor(R.color.accent_teal))
                                .geodesic(true));
                        smoothedCameraTarget = istanbul;
                        smoothedCameraBearing = initialBearing;

                        flightTimer = new CountDownTimer(duration, 32) {

                            private int tickCount = 0;

                            @Override
                            public void onTick(long millisUntilFinished) {
                                tickCount++;

                                int minutes = (int) (millisUntilFinished / 1000) / 60;
                                int seconds = (int) (millisUntilFinished / 1000) % 60;
                                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d",
                                        minutes, seconds));

                                float progress = 1f - ((float) millisUntilFinished / duration);
                                LatLng currentPosition = SphericalUtil.interpolate(istanbul, ankara, progress);
                                float bearing = (float) SphericalUtil.computeHeading(istanbul, ankara);

                                if (planeMarker != null) {
                                    planeMarker.setPosition(currentPosition);
                                    planeMarker.setRotation(bearing);
                                }

                                if (tickCount % 2 == 0) {
                                    LatLng lookAhead = SphericalUtil.interpolate(istanbul, ankara,
                                            Math.min(1f, progress + 0.008f));
                                    smoothedCameraTarget = smoothLatLng(smoothedCameraTarget, lookAhead, 0.34);
                                    smoothedCameraBearing = smoothBearing(smoothedCameraBearing, bearing, 0.22f);
                                    CameraPosition cameraPosition = new CameraPosition.Builder()
                                            .target(smoothedCameraTarget)
                                            .zoom(13.45f)
                                            .tilt(60f)
                                            .bearing(smoothedCameraBearing)
                                            .build();
                                    map.moveCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
                                }

                                if (tickCount % 6 == 0) {
                                    trailPoints.add(currentPosition);
                                    activeTrail.setPoints(trailPoints);

                                    long remainingMeters = (long) SphericalUtil.computeDistanceBetween(
                                            currentPosition, ankara);
                                    tvRemainingKm.setText(getString(R.string.flight_km_value,
                                            remainingMeters / 1000));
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
        String minutesText = etFlightMinutes.getText().toString().trim();

        if (minutesText.isEmpty()) {
            showDurationError(getString(R.string.flight_error_empty_duration));
            return -1;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(minutesText);
        } catch (NumberFormatException e) {
            showDurationError(getString(R.string.flight_error_invalid_duration));
            return -1;
        }

        if (minutes <= 0) {
            showDurationError(getString(R.string.flight_error_min_duration));
            return -1;
        }

        if (minutes > MAX_FLIGHT_MINUTES) {
            showDurationError(getString(R.string.flight_error_max_duration));
            return -1;
        }

        etFlightMinutes.setError(null);
        activeDurationMinutes = minutes;
        return minutes * 60 * 1000L;
    }

    private void showDurationError(String message) {
        etFlightMinutes.setError(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void completeFlight() {
        isFlying = false;
        tvTimer.setText(R.string.flight_timer_initial);
        tvTimer.setTextColor(Color.WHITE);
        if (planeMarker != null) {
            planeMarker.setPosition(ankara);
        }
        FlightTicket ticket = store.completeTicket(activeTicketId, true);
        activeTicketId = null;
        resetUI();
        showResultDialog(ticket, true);
    }

    private void cancelFlight() {
        cancelActiveTimer();
        isFlying = false;
        tvTimer.setTextColor(Color.WHITE);
        if (planeMarker != null) {
            planeMarker.setPosition(istanbul);
        }
        if (map != null) {
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(40.5, 31.0), 6f));
        }
        FlightTicket ticket = store.completeTicket(activeTicketId, false);
        activeTicketId = null;
        resetUI();
        showResultDialog(ticket, false);
    }

    private void resetUI() {
        isFlying = false;
        etFlightMinutes.setEnabled(true);
        etFlightMinutes.setVisibility(View.VISIBLE);
        etFlightMinutes.setError(null);
        btnStartFlight.setEnabled(map != null);
        btnStartFlight.setText(R.string.flight_start_button);
        btnStartFlight.setBackgroundColor(getColor(R.color.accent_teal));
        btnStartFlight.setTextColor(Color.WHITE);
        flightDataPanel.setVisibility(View.VISIBLE);
        tvTimer.setText(R.string.flight_timer_initial);
        updateTopFlightInfo();
        clearFlightArtifacts();
        if (map == null) {
            btnStartFlight.setText(R.string.flight_map_loading);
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
        updateTopFlightInfo();
        if (tvRewardPreview != null) {
            tvRewardPreview.setText(store.estimateMiles(activeDurationMinutes, seatClass, true)
                    + " token");
        }
    }

    private void updateTopFlightInfo() {
        long totalMeters = (long) SphericalUtil.computeDistanceBetween(istanbul, ankara);
        tvRemainingKm.setText(getString(R.string.flight_km_value, totalMeters / 1000));
        if (tvRewardPreview != null) {
            tvRewardPreview.setText(store.estimateMiles(activeDurationMinutes, seatClass, true)
                    + " token");
        }
    }

    private LatLng smoothLatLng(LatLng previous, LatLng target, double factor) {
        if (previous == null) {
            return target;
        }
        double lat = previous.latitude + (target.latitude - previous.latitude) * factor;
        double lng = previous.longitude + (target.longitude - previous.longitude) * factor;
        return new LatLng(lat, lng);
    }

    private float smoothBearing(float previous, float target, float factor) {
        float delta = ((target - previous + 540f) % 360f) - 180f;
        float value = previous + delta * factor;
        return (value + 360f) % 360f;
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

    private void readPrepExtras() {
        activeTicketId = getIntent().getStringExtra(FlightPrepActivity.EXTRA_TICKET_ID);
        activeDurationMinutes = getIntent().getIntExtra(
                FlightPrepActivity.EXTRA_DURATION_MINUTES, activeDurationMinutes);
        String mode = getIntent().getStringExtra(FlightPrepActivity.EXTRA_FOCUS_MODE);
        String seat = getIntent().getStringExtra(FlightPrepActivity.EXTRA_SEAT_NO);
        String seatType = getIntent().getStringExtra(FlightPrepActivity.EXTRA_SEAT_CLASS);
        if (mode != null) {
            focusMode = mode;
        }
        if (seat != null) {
            seatNo = seat;
        }
        if (seatType != null) {
            seatClass = seatType;
        }
    }

    private void ensureActiveTicket() {
        if (activeTicketId != null && store.findTicket(activeTicketId) != null) {
            return;
        }
        FlightTicket ticket = store.createBoardingPass(activeDurationMinutes, focusMode,
                seatNo.isEmpty() ? "2A" : seatNo, seatClass, "Istanbul", "Ankara");
        activeTicketId = ticket.id;
        passengerTarget = ticket.passengers;
    }

    private void showResultDialog(FlightTicket ticket, boolean completed) {
        if (ticket == null) {
            return;
        }
        String title = completed ? "Ucus tamamlandi" : "Acil inis yapildi";
        String body = completed
                ? "Harika is. Bilet kaydedildi ve odullerin hesaba eklendi."
                : "Bilet acil inis olarak kaydedildi. Hazir oldugunda yeni rota seni bekler.";
        String message = body + "\n\n" +
                "Sure: " + ticket.durationMinutes + " dk\n" +
                "Mil: " + ticket.earnedMiles + "\n" +
                "XP: " + ticket.earnedXp + "\n" +
                "Yolcu: " + ticket.passengers;
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Ana Sayfa", (dialog, which) -> finish())
                .setNegativeButton("Yeni ucus", (dialog, which) -> {
                    startActivity(new android.content.Intent(this, FlightPrepActivity.class));
                    finish();
                })
                .show();
    }

    private BitmapDescriptor getPlaneMarker() {
        int size = 112;
        Bitmap image = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);

        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setColor(Color.argb(70, 155, 109, 255));

        Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        shadowPaint.setColor(Color.argb(110, 18, 8, 30));

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.WHITE);
        bodyPaint.setStyle(Paint.Style.FILL);

        Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        edgePaint.setColor(Color.argb(210, 220, 206, 249));
        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(2.6f);

        Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        accentPaint.setColor(getColor(R.color.accent_violet));
        accentPaint.setStyle(Paint.Style.FILL);

        Path plane = new Path();
        plane.moveTo(56f, 7f);
        plane.cubicTo(60f, 18f, 65f, 33f, 70f, 48f);
        plane.lineTo(101f, 66f);
        plane.lineTo(94f, 79f);
        plane.lineTo(66f, 70f);
        plane.lineTo(61f, 97f);
        plane.lineTo(56f, 105f);
        plane.lineTo(51f, 97f);
        plane.lineTo(46f, 70f);
        plane.lineTo(18f, 79f);
        plane.lineTo(11f, 66f);
        plane.lineTo(42f, 48f);
        plane.cubicTo(47f, 33f, 52f, 18f, 56f, 7f);
        plane.close();

        canvas.drawCircle(56f, 58f, 33f, glowPaint);
        canvas.save();
        canvas.translate(0f, 5f);
        canvas.drawPath(plane, shadowPaint);
        canvas.restore();
        canvas.drawPath(plane, bodyPaint);
        canvas.drawPath(plane, edgePaint);

        Path accent = new Path();
        accent.moveTo(56f, 12f);
        accent.cubicTo(61f, 25f, 66f, 39f, 70f, 49f);
        accent.lineTo(84f, 57f);
        accent.lineTo(58f, 61f);
        accent.close();
        canvas.drawPath(accent, accentPaint);

        return BitmapDescriptorFactory.fromBitmap(image);
    }
}
