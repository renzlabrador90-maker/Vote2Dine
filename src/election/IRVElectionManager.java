package election;

import model.Ballot;
import model.Meal;

import java.util.*;
import java.util.stream.Collectors;

public class IRVElectionManager {
    private List<Meal> availableMeals;
    private List<Ballot> ballots;
    private Map<String, Meal> winningMeals; // Day_MealType -> Meal

    public IRVElectionManager() {
        this.availableMeals = new ArrayList<>();
        this.ballots = new ArrayList<>();
        this.winningMeals = new HashMap<>();
    }

    public void setAvailableMeals(List<Meal> meals) {
        this.availableMeals = meals;
    }

    public void addBallot(Ballot ballot) {
        this.ballots.add(ballot);
    }

    public void clearBallots() {
        this.ballots.clear();
    }

    public ElectionResult calculateWinner(List<Meal> candidates) {
        if (candidates.isEmpty() || ballots.isEmpty())
            return null;

        List<String> activeCandidateIds = candidates.stream().map(Meal::getId).collect(Collectors.toList());
        List<List<String>> activeBallots = ballots.stream()
                .map(b -> new ArrayList<>(b.getRankedMealIds()))
                .collect(Collectors.toList());

        int round = 1;
        List<RoundDetail> roundDetails = new ArrayList<>();

        while (true) {
            Map<String, Integer> counts = new HashMap<>();
            activeCandidateIds.forEach(id -> counts.put(id, 0));

            for (List<String> ballot : activeBallots) {
                while (!ballot.isEmpty() && !activeCandidateIds.contains(ballot.get(0))) {
                    ballot.remove(0);
                }
                if (!ballot.isEmpty()) {
                    String firstChoice = ballot.get(0);
                    counts.put(firstChoice, counts.get(firstChoice) + 1);
                }
            }

            int totalVotes = activeBallots.stream().filter(b -> !b.isEmpty()).mapToInt(b -> 1).sum();
            if (totalVotes == 0)
                break;

            roundDetails.add(new RoundDetail(round, new HashMap<>(counts)));

            // Check for majority
            String majorityWinner = null;
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                if (entry.getValue() > totalVotes / 2) {
                    majorityWinner = entry.getKey();
                    break;
                }
            }

            if (majorityWinner != null) {
                return new ElectionResult(majorityWinner, roundDetails);
            }

            // If no majority, eliminate lowest
            int minVotes = counts.values().stream().min(Integer::compare).orElse(0);
            List<String> toEliminate = counts.entrySet().stream()
                    .filter(e -> e.getValue() == minVotes)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // If all are tied, just pick one to eliminate or break
            if (toEliminate.size() == activeCandidateIds.size()) {
                // Return whoever has most votes or just the first
                String winner = counts.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse(null);
                return new ElectionResult(winner, roundDetails);
            }

            activeCandidateIds.removeAll(toEliminate);
            round++;
        }

        return null;
    }

    public static class ElectionResult {
        public String winnerId;
        public List<RoundDetail> rounds;

        public ElectionResult(String winnerId, List<RoundDetail> rounds) {
            this.winnerId = winnerId;
            this.rounds = rounds;
        }
    }

    public static class RoundDetail {
        public int roundNumber;
        public Map<String, Integer> voteCounts;

        public RoundDetail(int roundNumber, Map<String, Integer> voteCounts) {
            this.roundNumber = roundNumber;
            this.voteCounts = voteCounts;
        }
    }
}
