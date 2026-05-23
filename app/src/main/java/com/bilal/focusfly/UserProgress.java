package com.bilal.focusfly;

import org.json.JSONException;
import org.json.JSONObject;

public class UserProgress {
    public int totalMiles;
    public int totalXp;
    public int level;
    public int streak;
    public int completedFlights;
    public int emergencyLandings;
    public int totalFocusMinutes;
    public int totalPassengers;
    public int totalDistanceKm;

    public UserProgress() {
        level = 1;
        streak = 0;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject json = new JSONObject();
        json.put("totalMiles", totalMiles);
        json.put("totalXp", totalXp);
        json.put("level", level);
        json.put("streak", streak);
        json.put("completedFlights", completedFlights);
        json.put("emergencyLandings", emergencyLandings);
        json.put("totalFocusMinutes", totalFocusMinutes);
        json.put("totalPassengers", totalPassengers);
        json.put("totalDistanceKm", totalDistanceKm);
        return json;
    }

    public static UserProgress fromJson(JSONObject json) {
        UserProgress progress = new UserProgress();
        progress.totalMiles = json.optInt("totalMiles");
        progress.totalXp = json.optInt("totalXp");
        progress.level = Math.max(1, json.optInt("level", 1));
        progress.streak = json.optInt("streak");
        progress.completedFlights = json.optInt("completedFlights");
        progress.emergencyLandings = json.optInt("emergencyLandings");
        progress.totalFocusMinutes = json.optInt("totalFocusMinutes");
        progress.totalPassengers = json.optInt("totalPassengers");
        progress.totalDistanceKm = json.optInt("totalDistanceKm");
        return progress;
    }
}
