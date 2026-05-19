// Guess.java
// Represents one player guess and evaluates GREEN/YELLOW/GRAY feedback.
// Uses a two-pass algorithm to handle duplicate letters correctly.

public class Guess {

    // Constants for feedback values
    public static final String GREEN  = "GREEN";
    public static final String YELLOW = "YELLOW";
    public static final String GRAY   = "GRAY";

    private static final int WORD_LENGTH = 5;

    private String guessWord;
    private String targetWord;
    private String[] feedback;   // one entry per letter: GREEN, YELLOW, or GRAY
    private boolean evaluated;

    // Constructor: stores words and immediately evaluates the guess
    public Guess(String guessWord, String targetWord) {
        this.guessWord  = guessWord;
        this.targetWord = targetWord;
        this.feedback   = new String[WORD_LENGTH];
        this.evaluated  = false;
        evaluate();
    }

    // Evaluates the guess against the target word using a two-pass approach
    // to correctly handle duplicate letters without double-counting.
    private void evaluate() {
        // Step 1: start everything as GRAY
        for (int i = 0; i < WORD_LENGTH; i++) {
            feedback[i] = GRAY;
        }

        // Step 2: track which target positions have already been "claimed"
        boolean[] targetUsed = new boolean[WORD_LENGTH];

        // Step 3: first pass — find exact matches (GREEN)
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guessWord.charAt(i) == targetWord.charAt(i)) {
                feedback[i]    = GREEN;
                targetUsed[i]  = true;
            }
        }

        // Step 4: second pass — find letters in wrong positions (YELLOW)
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (feedback[i].equals(GREEN)) {
                continue; // already handled above
            }
            // look for this letter somewhere in target that isn't used yet
            for (int j = 0; j < WORD_LENGTH; j++) {
                if (!targetUsed[j] && guessWord.charAt(i) == targetWord.charAt(j)) {
                    feedback[i]   = YELLOW;
                    targetUsed[j] = true;
                    break;
                }
            }
        }

        evaluated = true;
    }

    // Returns the feedback array (GREEN/YELLOW/GRAY for each position)
    public String[] getFeedback() {
        return feedback;
    }

    // Returns the word the player guessed
    public String getGuessWord() {
        return guessWord;
    }

    // Returns true when every letter is GREEN (player won)
    public boolean isCorrect() {
        for (String result : feedback) {
            if (!result.equals(GREEN)) {
                return false;
            }
        }
        return true;
    }

    // Returns a simple text representation of this guess and its feedback
    public String toString() {
        String result = guessWord.toUpperCase() + " -> ";
        for (int i = 0; i < WORD_LENGTH; i++) {
            result += feedback[i] + " ";
        }
        return result.trim();
    }
}
