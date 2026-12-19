package net.nopp.ac.check;

/**
 * Check categories.
 */
public enum CheckType {
    MOVEMENT("movement"),
    COMBAT("combat"),
    PLAYER("player"),
    EXPLOIT("exploit"),
    INVENTORY("inventory");

    private final String id;

    CheckType(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public String display() {
        return Character.toUpperCase(id.charAt(0)) + id.substring(1);
    }
}
