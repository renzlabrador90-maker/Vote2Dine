package model;

import java.util.UUID;

public class Roommate {
    private final String id;
    private String name;
    private String assignedSpace;
    private boolean active;
    private String preferences;
    private String restrictions;

    public Roommate(String name, String assignedSpace) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.assignedSpace = assignedSpace;
        this.active = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAssignedSpace() { return assignedSpace; }
    public boolean isActive() { return active; }
    public String getPreferences() { return preferences; }
    public String getRestrictions() { return restrictions; }

    public void setName(String name) { this.name = name; }
    public void setAssignedSpace(String assignedSpace) { this.assignedSpace = assignedSpace; }
    public void setActive(boolean active) { this.active = active; }
    public void setPreferences(String preferences) { this.preferences = preferences; }
    public void setRestrictions(String restrictions) { this.restrictions = restrictions; }

    @Override
    public String toString() {
        return name;
    }
}
