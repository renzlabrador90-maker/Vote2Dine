package model;

import java.util.UUID;

public class Meal {
    private final String id;
    private String name;
    private String category; // Breakfast, Lunch, Dinner
    private String description;
    private String imagePath;
    private ScheduleType scheduleType;

    public enum ScheduleType {
        BREAKFAST, LUNCH, DINNER
    }

    public Meal(String name, String category, String description, ScheduleType scheduleType) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.category = category;
        this.description = description;
        this.scheduleType = scheduleType;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public ScheduleType getScheduleType() { return scheduleType; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setScheduleType(ScheduleType scheduleType) { this.scheduleType = scheduleType; }

    @Override
    public String toString() {
        return name;
    }
}
