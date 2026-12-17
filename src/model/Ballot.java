package model;

import java.util.ArrayList;
import java.util.List;

public class Ballot {
    private final String roommateId;
    private final List<String> rankedMealIds;

    public Ballot(String roommateId) {
        this.roommateId = roommateId;
        this.rankedMealIds = new ArrayList<>();
    }

    public String getRoommateId() { return roommateId; }
    public List<String> getRankedMealIds() { return rankedMealIds; }

    public void addRank(String mealId) {
        rankedMealIds.add(mealId);
    }

    public void clearRanks() {
        rankedMealIds.clear();
    }
}
