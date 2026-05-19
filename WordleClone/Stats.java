// Stats.java
// Tracks and displays player statistics across an entire session.

public class Stats {

    private int gamesPlayed;
    private int gamesWon;
    private int currentStreak;
    private int maxStreak;
    private int[] guessDist;   // index 0 = won on guess 1, index 5 = won on guess 6

    private static final int MAX_GUESSES = 6;

    // Constructor: initialises all counters to zero
    public Stats() {
        gamesPlayed    = 0;
        gamesWon       = 0;
        currentStreak  = 0;
        maxStreak      = 0;
        guessDist      = new int[MAX_GUESSES];
    }

    // Records a win and updates the guess distribution and streak
    public void recordWin(int guesses) {
        gamesPlayed++;
        gamesWon++;
        currentStreak++;
        if (currentStreak > maxStreak) {
            maxStreak = currentStreak;
        }
        // guesses is 1-based; store in 0-based array
        if (guesses >= 1 && guesses <= MAX_GUESSES) {
            guessDist[guesses - 1]++;
        }
    }

    // Records a loss and resets the current streak
    public void recordLoss() {
        gamesPlayed++;
        currentStreak = 0;
    }

    // Calculates and returns the win percentage (0 if no games played)
    private int getWinPercent() {
        if (gamesPlayed == 0) {
            return 0;
        }
        return (int) Math.round((gamesWon * 100.0) / gamesPlayed);
    }

    // Prints a formatted stats screen with a guess distribution bar chart
    public void displayStats() {
        System.out.println();
        System.out.println("════════ YOUR STATS ════════");
        System.out.println("Played: " + gamesPlayed
                + "  |  Win%: " + getWinPercent()
                + "  |  Streak: " + currentStreak
                + "  |  Best: " + maxStreak);
        System.out.println();
        System.out.println("Guess Distribution:");

        // Find the max value so bars scale relative to each other
        int maxVal = 1;
        for (int count : guessDist) {
            if (count > maxVal) {
                maxVal = count;
            }
        }

        for (int i = 0; i < MAX_GUESSES; i++) {
            int count = guessDist[i];
            // build a bar of asterisks proportional to count
            String bar = "";
            for (int j = 0; j < count; j++) {
                bar += "*";
            }
            System.out.println((i + 1) + " | " + bar + " (" + count + ")");
        }
        System.out.println("════════════════════════════");
        System.out.println();
    }
}
