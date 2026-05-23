package com.bilal.focusfly;

public class Goal {
    public final String id;
    public final String title;
    public final String description;
    public final int currentValue;
    public final int targetValue;
    public final String rewardText;

    public Goal(String id, String title, String description, int currentValue,
                int targetValue, String rewardText) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.currentValue = currentValue;
        this.targetValue = targetValue;
        this.rewardText = rewardText;
    }

    public boolean isCompleted() {
        return currentValue >= targetValue;
    }
}
