package com.bilal.focusfly;

import org.json.JSONException;
import org.json.JSONObject;

public class FlightTicket {
    public static final String STATUS_IN_PROGRESS = "DEVAM_EDIYOR";
    public static final String STATUS_COMPLETED = "TAMAMLANDI";
    public static final String STATUS_EMERGENCY = "ACIL_INIS";

    public String id;
    public String flightNo;
    public long dateTime;
    public String focusMode;
    public int durationMinutes;
    public String seatNo;
    public String seatClass;
    public String departure;
    public String destination;
    public String status;
    public int earnedMiles;
    public int earnedXp;
    public int passengers;
    public int distanceKm;

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("flightNo", flightNo);
        json.put("dateTime", dateTime);
        json.put("focusMode", focusMode);
        json.put("durationMinutes", durationMinutes);
        json.put("seatNo", seatNo);
        json.put("seatClass", seatClass);
        json.put("departure", departure);
        json.put("destination", destination);
        json.put("status", status);
        json.put("earnedMiles", earnedMiles);
        json.put("earnedXp", earnedXp);
        json.put("passengers", passengers);
        json.put("distanceKm", distanceKm);
        return json;
    }

    public static FlightTicket fromJson(JSONObject json) {
        FlightTicket ticket = new FlightTicket();
        ticket.id = json.optString("id");
        ticket.flightNo = json.optString("flightNo");
        ticket.dateTime = json.optLong("dateTime");
        ticket.focusMode = json.optString("focusMode", "Ders Calisma");
        ticket.durationMinutes = json.optInt("durationMinutes", 25);
        ticket.seatNo = json.optString("seatNo", "-");
        ticket.seatClass = json.optString("seatClass", "Standart");
        ticket.departure = json.optString("departure", "Istanbul");
        ticket.destination = json.optString("destination", "Ankara");
        ticket.status = json.optString("status", STATUS_IN_PROGRESS);
        ticket.earnedMiles = json.optInt("earnedMiles");
        ticket.earnedXp = json.optInt("earnedXp");
        ticket.passengers = json.optInt("passengers");
        ticket.distanceKm = json.optInt("distanceKm");
        return ticket;
    }
}
