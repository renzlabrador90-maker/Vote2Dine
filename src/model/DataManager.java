package model;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static DataManager instance;
    private final List<Roommate> roommates;
    private final List<Meal> meals;
    private final List<VotingSession> sessions;
    private final java.util.Map<String, Meal> plannedMeals; // "Monday_BREAKFAST" -> Meal

    private DataManager() {
        roommates = new ArrayList<>();
        meals = new ArrayList<>();
        sessions = new ArrayList<>();
        plannedMeals = new java.util.HashMap<>();
    }

    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    public List<Roommate> getRoommates() { return roommates; }
    public List<Meal> getMeals() { return meals; }
    public List<VotingSession> getSessions() { return sessions; }
    public java.util.Map<String, Meal> getPlannedMeals() { return plannedMeals; }

    public void addRoommate(Roommate r) { roommates.add(r); }
    public void addMeal(Meal m) { meals.add(m); }
    public void addSession(VotingSession s) { sessions.add(s); }
    
    public void planMeal(String day, Meal.ScheduleType type, Meal meal) {
        plannedMeals.put(day + "_" + type.name(), meal);
    }
    
    public void removePlannedMeal(String day, Meal.ScheduleType type) {
        plannedMeals.remove(day + "_" + type.name());
    }
    
    public int getActiveRoommateCount() {
        return (int) roommates.stream().filter(Roommate::isActive).count();
    }

    public static int getDaysInCurrentMonth() {
        return YearMonth.now().lengthOfMonth();
    }

    public int getPlannedMealCount() {
        return plannedMeals.size();
    }

    public Meal getLatestSessionWinner() {
        if (sessions.isEmpty()) {
            return null;
        }
        return sessions.get(sessions.size() - 1).winner;
    }

    public List<VotingSession> getRecentSessions(int limit) {
        if (sessions.isEmpty()) return new ArrayList<>();
        int size = sessions.size();
        int start = Math.max(0, size - limit);
        List<VotingSession> recent = new ArrayList<>(sessions.subList(start, size));
        java.util.Collections.reverse(recent);
        return recent;
    }

    public List<String> getUpcomingMealsList(int limit) {
        List<String> upcoming = new ArrayList<>();
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        Meal.ScheduleType[] types = Meal.ScheduleType.values();
        
        for (String day : days) {
            List<String> pendingTypes = new ArrayList<>();
            for (Meal.ScheduleType type : types) {
                String key = day + "_" + type.name();
                if (!plannedMeals.containsKey(key)) {
                    String typeName = type.name().substring(0, 1).toUpperCase() + type.name().substring(1).toLowerCase();
                    pendingTypes.add(typeName);
                }
            }
            if (!pendingTypes.isEmpty()) {
                upcoming.add(day + ": " + String.join(", ", pendingTypes) + " (Pending)");
            } else {
                upcoming.add(day + ": All planned");
            }
        }
        return upcoming;
    }

    public static class VotingSession {
        public String day;
        public String type;
        public Meal winner;
        public int totalVotes;
        public int rounds;
        public int candidateCount;
        public List<String> eliminationLog;

        public VotingSession(String day, String type, Meal winner, int totalVotes, int rounds, int candidateCount, List<String> log) {
            this.day = day;
            this.type = type;
            this.winner = winner;
            this.totalVotes = totalVotes;
            this.rounds = rounds;
            this.candidateCount = candidateCount;
            this.eliminationLog = log;
        }
    }
}
