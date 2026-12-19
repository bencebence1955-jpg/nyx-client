package dev.nyx.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), PLAYER("Player"),
    RENDER("Render"), WORLD("World"), MISC("Misc");

    public final String displayName;
    Category(String displayName) { this.displayName = displayName; }
}
