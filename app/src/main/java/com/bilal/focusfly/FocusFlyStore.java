package com.bilal.focusfly;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class FocusFlyStore {
    private static final String PREF_NAME = "focusfly_store";
    private static final String KEY_TICKETS = "tickets_json";
    private static final String KEY_PROGRESS = "progress_json";

    private final SharedPreferences prefs;

    public FocusFlyStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public FlightTicket createBoardingPass(int durationMinutes, String focusMode, String seatNo,
                                           String seatClass, String departure, String destination) {
        FlightTicket ticket = new FlightTicket();
        ticket.id = UUID.randomUUID().toString();
        ticket.flightNo = String.format(Locale.US, "FF-%04d",
                Math.abs(ticket.id.hashCode()) % 10000);
        ticket.dateTime = System.currentTimeMillis();
        ticket.focusMode = focusMode;
        ticket.durationMinutes = durationMinutes;
        ticket.seatNo = seatNo;
        ticket.seatClass = seatClass;
        ticket.departure = departure;
        ticket.destination = destination;
        ticket.status = FlightTicket.STATUS_IN_PROGRESS;
        ticket.earnedMiles = estimateMiles(durationMinutes, seatClass, true);
        ticket.earnedXp = estimateXp(durationMinutes, seatClass, true);
        ticket.passengers = 110 + (Math.abs(ticket.id.hashCode()) % 70);
        ticket.distanceKm = 352;

        List<FlightTicket> tickets = getTicketsOldestFirst();
        tickets.add(ticket);
        saveTickets(tickets);
        return ticket;
    }

    public FlightTicket completeTicket(String ticketId, boolean completed) {
        List<FlightTicket> tickets = getTicketsOldestFirst();
        FlightTicket completedTicket = null;
        for (FlightTicket ticket : tickets) {
            if (ticket.id.equals(ticketId)) {
                applyResult(ticket, completed);
                completedTicket = ticket;
                break;
            }
        }

        if (completedTicket != null) {
            saveTickets(tickets);
            updateProgress(completedTicket, completed);
        }
        return completedTicket;
    }

    public FlightTicket findTicket(String ticketId) {
        for (FlightTicket ticket : getTickets()) {
            if (ticket.id.equals(ticketId)) {
                return ticket;
            }
        }
        return null;
    }

    public List<FlightTicket> getTickets() {
        List<FlightTicket> tickets = getTicketsOldestFirst();
        Collections.reverse(tickets);
        return tickets;
    }

    public UserProgress getProgress() {
        String raw = prefs.getString(KEY_PROGRESS, null);
        if (raw == null) {
            return new UserProgress();
        }
        try {
            return UserProgress.fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return new UserProgress();
        }
    }

    public List<Goal> getGoals() {
        UserProgress progress = getProgress();
        List<Goal> goals = new ArrayList<>();
        goals.add(new Goal("daily-flight", "1 ucus tamamla",
                "Bugun en az bir odak ucusunu piste indir.", Math.min(progress.completedFlights, 1),
                1, "+40 XP"));
        goals.add(new Goal("daily-focus", "60 dakika odaklan",
                "Toplam odak sureni bugun 60 dakikaya yaklastir.",
                Math.min(progress.totalFocusMinutes, 60), 60, "+120 mil"));
        goals.add(new Goal("daily-miles", "100 mil kazan",
                "Kisa ucuslar bile rotayi buyutur.", Math.min(progress.totalMiles, 100),
                100, "Mor bilet temasi"));
        goals.add(new Goal("weekly-flights", "10 ucus tamamla",
                "Haftalik ritmini havada tut.", Math.min(progress.completedFlights, 10),
                10, "Pilot rozeti"));
        goals.add(new Goal("weekly-streak", "3 gun seri yap",
                "Uc gun ust uste sakin kalkis.", Math.min(progress.streak, 3),
                3, "+250 XP"));
        return goals;
    }

    public List<CollectionItem> getCollectionItems() {
        UserProgress progress = getProgress();
        List<CollectionItem> items = new ArrayList<>();
        items.add(new CollectionItem("skin-lavender", "Lavanta Jet", "Ucak skini",
                progress.completedFlights >= 1, "1 ucus tamamla"));
        items.add(new CollectionItem("stamp-ist", "Istanbul damgasi", "Pasaport damgasi",
                progress.completedFlights >= 1, "IST rotasini tamamla"));
        items.add(new CollectionItem("postcard-ank", "Ankara kartpostali", "Sehir kartpostali",
                progress.totalDistanceKm >= 300, "300 km uc"));
        items.add(new CollectionItem("badge-calm", "Sakin Kalkis", "Rozet",
                progress.totalFocusMinutes >= 60, "60 dakika odaklan"));
        items.add(new CollectionItem("decor-neon", "Mor hangar isigi", "Hangar dekoru",
                progress.level >= 3, "Seviye 3'e ulas"));
        return items;
    }

    public int estimateMiles(int durationMinutes, String seatClass, boolean completed) {
        double miles = durationMinutes * 4.0;
        if ("Premium".equals(seatClass)) {
            miles *= 1.10;
        }
        if (!completed) {
            miles *= 0.35;
        }
        return (int) Math.round(miles);
    }

    public int estimateXp(int durationMinutes, String seatClass, boolean completed) {
        double xp = durationMinutes * 10.0;
        if ("Cam Kenarı".equals(seatClass)) {
            xp *= 1.05;
        }
        if (!completed) {
            xp *= 0.35;
        }
        return (int) Math.round(xp);
    }

    private void applyResult(FlightTicket ticket, boolean completed) {
        ticket.status = completed ? FlightTicket.STATUS_COMPLETED : FlightTicket.STATUS_EMERGENCY;
        ticket.earnedMiles = estimateMiles(ticket.durationMinutes, ticket.seatClass, completed);
        ticket.earnedXp = estimateXp(ticket.durationMinutes, ticket.seatClass, completed);
        if (!completed) {
            ticket.passengers = Math.max(0, ticket.passengers / 3);
            ticket.distanceKm = Math.max(0, ticket.distanceKm / 3);
        }
    }

    private void updateProgress(FlightTicket ticket, boolean completed) {
        UserProgress progress = getProgress();
        progress.totalMiles += ticket.earnedMiles;
        progress.totalXp += ticket.earnedXp;
        progress.level = Math.max(1, (progress.totalXp / 500) + 1);
        progress.totalPassengers += ticket.passengers;
        progress.totalDistanceKm += ticket.distanceKm;

        if (completed) {
            progress.completedFlights++;
            progress.totalFocusMinutes += ticket.durationMinutes;
            progress.streak = Math.max(1, progress.streak + 1);
        } else {
            progress.emergencyLandings++;
            progress.streak = Math.max(0, progress.streak - 1);
        }

        try {
            prefs.edit().putString(KEY_PROGRESS, progress.toJson().toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    private List<FlightTicket> getTicketsOldestFirst() {
        List<FlightTicket> tickets = new ArrayList<>();
        String raw = prefs.getString(KEY_TICKETS, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                tickets.add(FlightTicket.fromJson(array.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return tickets;
    }

    private void saveTickets(List<FlightTicket> tickets) {
        JSONArray array = new JSONArray();
        for (FlightTicket ticket : tickets) {
            try {
                array.put(ticket.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_TICKETS, array.toString()).apply();
    }
}
