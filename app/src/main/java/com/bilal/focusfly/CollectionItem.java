package com.bilal.focusfly;

public class CollectionItem {
    public final String id;
    public final String title;
    public final String type;
    public final boolean isUnlocked;
    public final String unlockCondition;

    public CollectionItem(String id, String title, String type, boolean isUnlocked,
                          String unlockCondition) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.isUnlocked = isUnlocked;
        this.unlockCondition = unlockCondition;
    }
}
