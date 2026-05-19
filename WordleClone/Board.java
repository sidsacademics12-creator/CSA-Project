// Board.java
// Handles all console rendering: the game board, keyboard tracker, and banners.

import java.util.ArrayList;

public class Board {

    private ArrayList<Guess> guesses;
    private int maxGuesses;

    // ANSI color codes
    private static final String ANSI_GREEN  = "[42m[1m";
    private static final String ANSI_YELLOW = "[43m[1m";
    private static final String ANSI_GRAY   = "[100m[1m";
    private static final String ANSI_RESET  = "[0m";
    private static final String ANSI_BOLD   = "[1m";

    private static final int WORD_LENGTH  = 5;
    private static final int MAX_GUESSES  = 6;

    // Whether this terminal supports ANSI colour codes
    private boolean ansiSupported;

    // Constructor: initialises an empty board and detects ANSI support
    public Board() {
        guesses       = new ArrayList<Guess>();
        maxGuesses    = MAX_GUESSES;
        ansiSupported = detectAnsi();
    }

    // Returns true when the runtime environment likely supports ANSI codes
    private boolean detectAnsi() {
        String term = System.getenv("TERM");
        String colorTerm = System.getenv("COLORTERM");
        // Windows cmd typically lacks ANSI; most Unix terminals have TERM set
        if (term != null && !term.equals("dumb")) {
            return true;
        }
        if (colorTerm != null) {
            return true;
        }
        // Default to true for modern terminals; fallback handled at display time
        return true;
    }

    // Adds a completed Guess to the board
    public void addGuess(Guess g) {
        guesses.add(g);
    }

    // Renders the full board (all past guesses + blank rows for remaining turns)
    public void display() {
        System.out.println("  ┌───┬───┬───┬───┬───┐");

        for (int row = 0; row < maxGuesses; row++) {
            System.out.print("  │");
            if (row < guesses.size()) {
                // Show a filled row with colour feedback
                Guess g = guesses.get(row);
                String word     = g.getGuessWord().toUpperCase();
                String[] fb     = g.getFeedback();
                for (int col = 0; col < WORD_LENGTH; col++) {
                    String letter = String.valueOf(word.charAt(col));
                    System.out.print(" " + colourLetter(letter, fb[col]) + " │");
                }
            } else {
                // Empty row
                for (int col = 0; col < WORD_LENGTH; col++) {
                    System.out.print("   │");
                }
            }
            System.out.println();

            // Print divider between rows (not after the last row)
            if (row < maxGuesses - 1) {
                System.out.println("  ├───┼───┼───┼───┼───┤");
            }
        }

        System.out.println("  └───┴───┴───┴───┴───┘");
        System.out.println();
    }

    // Returns a single letter wrapped in the appropriate colour escape codes
    // or in bracket notation if ANSI is not supported
    private String colourLetter(String letter, String feedback) {
        if (ansiSupported) {
            String colour;
            if (feedback.equals(Guess.GREEN)) {
                colour = ANSI_GREEN;
            } else if (feedback.equals(Guess.YELLOW)) {
                colour = ANSI_YELLOW;
            } else {
                colour = ANSI_GRAY;
            }
            return colour + letter + ANSI_RESET;
        } else {
            // Bracket fallback
            if (feedback.equals(Guess.GREEN)) {
                return letter + "[G]";
            } else if (feedback.equals(Guess.YELLOW)) {
                return letter + "[Y]";
            } else {
                return letter + "[_]";
            }
        }
    }

    // Displays the on-screen keyboard with each letter coloured by best status
    // letterStatus contains "GREEN", "YELLOW", "GRAY", or null for each letter A-Z
    public void displayKeyboard(String[] letterStatus) {
        String[] rows = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};
        System.out.println("  Keyboard:");
        for (String row : rows) {
            System.out.print("  ");
            for (int i = 0; i < row.length(); i++) {
                char ch = row.charAt(i);
                int index = ch - 'A';
                String status = letterStatus[index];
                String display = String.valueOf(ch);
                if (status == null) {
                    System.out.print(display + " ");
                } else {
                    System.out.print(colourLetter(display, status) + " ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    // Prints the welcome banner shown at the start of the program
    public void displayWelcomeBanner() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────┐");
        System.out.println("  │     " + ANSI_BOLD + "WORDLE CLONE" + ANSI_RESET + "              │");
        System.out.println("  │     AP CSA Final Project    │");
        System.out.println("  └─────────────────────────────┘");
        System.out.println();
    }

    // Prints the game instructions
    public void displayInstructions() {
        System.out.println("  HOW TO PLAY:");
        System.out.println("  - Guess the 5-letter word in 6 tries.");
        System.out.println("  - " + colourLetter("G", Guess.GREEN)
                + " GREEN  = correct letter, correct position");
        System.out.println("  - " + colourLetter("Y", Guess.YELLOW)
                + " YELLOW = correct letter, wrong position");
        System.out.println("  - " + colourLetter("X", Guess.GRAY)
                + " GRAY   = letter not in the word");
        System.out.println();
        System.out.println("  Commands: HELP | STATS | QUIT");
        System.out.println();
    }
}
