// WordleGame.java
// Core game controller. Handles the main loop, input validation,
// guess processing, and session management.

import java.util.ArrayList;
import java.util.Scanner;

public class WordleGame {

    private WordBank wordBank;
    private Board    board;
    private Stats    stats;
    private String   targetWord;
    private ArrayList<Guess> guessList;
    private int     guessCount;
    private boolean gameWon;
    private Scanner scanner;

    // Tracks the best known status of every letter A-Z for the keyboard display
    private String[] letterStatus;

    private static final int WORD_LENGTH  = 5;
    private static final int MAX_GUESSES  = 6;

    // Constructor: initialises shared objects used across every game round
    public WordleGame() {
        wordBank     = new WordBank();
        board        = new Board();
        stats        = new Stats();
        scanner      = new Scanner(System.in);
        letterStatus = new String[26];
    }

    // Resets all per-round state and selects a new target word
    public void startGame() {
        targetWord   = wordBank.getRandomWord();
        guessList    = new ArrayList<Guess>();
        guessCount   = 0;
        gameWon      = false;
        letterStatus = new String[26];
        board        = new Board();
    }

    // Outer loop: shows the banner once and then repeats games until the
    // player chooses to quit
    public void run() {
        board.displayWelcomeBanner();
        board.displayInstructions();

        boolean keepPlaying = true;
        while (keepPlaying) {
            startGame();
            play();
            keepPlaying = askPlayAgain();
        }

        stats.displayStats();
        System.out.println("  Thanks for playing! Goodbye!");
    }

    // Main game loop: displays the board and processes up to MAX_GUESSES guesses
    public void play() {
        clearScreen();
        board.displayWelcomeBanner();
        board.display();
        board.displayKeyboard(letterStatus);

        while (guessCount < MAX_GUESSES && !gameWon) {
            String input = getPlayerInput();

            // Handle special commands
            if (input.equalsIgnoreCase("help")) {
                board.displayInstructions();
                continue;
            }
            if (input.equalsIgnoreCase("stats")) {
                stats.displayStats();
                continue;
            }
            if (input.equalsIgnoreCase("quit")) {
                if (confirmQuit()) {
                    stats.displayStats();
                    System.out.println("  Thanks for playing! Goodbye!");
                    System.exit(0);
                }
                continue;
            }

            // Validate length
            if (input.length() != WORD_LENGTH) {
                System.out.println("  Your guess must be exactly 5 letters.");
                continue;
            }

            // Validate alphabetic
            if (!input.matches("[a-zA-Z]+")) {
                System.out.println("  Letters only please!");
                continue;
            }

            String lower = input.toLowerCase();

            // Validate against word bank
            if (!wordBank.isValidWord(lower)) {
                System.out.println("  Not a valid word. Try again.");
                continue;
            }

            processGuess(lower);
        }

        endGame(gameWon);
    }

    // Prompts the player for input and returns the trimmed raw string.
    // Loops until the player provides a non-empty line; exits on EOF.
    private String getPlayerInput() {
        while (true) {
            System.out.print("  Guess " + (guessCount + 1) + "/" + MAX_GUESSES + " -> ");
            if (!scanner.hasNextLine()) {
                // No more input available (e.g. piped input ended)
                System.out.println();
                System.exit(0);
            }
            String input = "";
            try {
                input = scanner.nextLine().trim();
            } catch (Exception e) {
                System.out.println("  Input error. Exiting.");
                System.exit(1);
            }
            if (input.isEmpty()) {
                System.out.println("  Please enter a word.");
                continue;
            }
            return input;
        }
    }

    // Creates a Guess, adds it to the board, and updates the keyboard tracker
    private void processGuess(String input) {
        Guess guess = new Guess(input, targetWord);
        guessList.add(guess);
        board.addGuess(guess);
        guessCount++;

        updateKeyboard(guess);

        clearScreen();
        board.displayWelcomeBanner();
        board.display();
        board.displayKeyboard(letterStatus);

        if (guess.isCorrect()) {
            gameWon = true;
        }
    }

    // Updates letterStatus with the best known result for each guessed letter
    private void updateKeyboard(Guess g) {
        String word = g.getGuessWord();
        String[] fb = g.getFeedback();

        for (int i = 0; i < WORD_LENGTH; i++) {
            int index = Character.toUpperCase(word.charAt(i)) - 'A';
            String current = letterStatus[index];
            String next    = fb[i];

            // Promote only: null -> GRAY -> YELLOW -> GREEN
            if (current == null) {
                letterStatus[index] = next;
            } else if (current.equals(Guess.GRAY) && !next.equals(Guess.GRAY)) {
                letterStatus[index] = next;
            } else if (current.equals(Guess.YELLOW) && next.equals(Guess.GREEN)) {
                letterStatus[index] = next;
            }
        }
    }

    // Displays the end-of-game message and updates statistics
    private void endGame(boolean won) {
        if (won) {
            System.out.println("  " + winMessage(guessCount));
            stats.recordWin(guessCount);
        } else {
            System.out.println("  The word was: " + targetWord.toUpperCase());
            stats.recordLoss();
        }
        System.out.println();
        stats.displayStats();
    }

    // Returns a celebration message based on how many guesses were used
    private String winMessage(int guesses) {
        switch (guesses) {
            case 1:  return "GENIUS! First try!";
            case 2:  return "Magnificent!";
            case 3:  return "Impressive!";
            case 4:  return "Solid!";
            case 5:  return "Phew! Cutting it close!";
            default: return "Got it... just barely!";
        }
    }

    // Asks the player to confirm before quitting
    private boolean confirmQuit() {
        System.out.print("  Are you sure you want to quit? (yes/no): ");
        if (!scanner.hasNextLine()) {
            return true;
        }
        String answer = "";
        try {
            answer = scanner.nextLine().trim().toLowerCase();
        } catch (Exception e) {
            return true;
        }
        return answer.equals("yes") || answer.equals("y");
    }

    // Asks the player whether they want to play again; re-prompts on bad input
    private boolean askPlayAgain() {
        while (true) {
            System.out.print("  Play again? (yes/no): ");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String answer = "";
            try {
                answer = scanner.nextLine().trim().toLowerCase();
            } catch (Exception e) {
                return false;
            }
            if (answer.equals("yes") || answer.equals("y")) {
                return true;
            } else if (answer.equals("no") || answer.equals("n")) {
                return false;
            } else {
                System.out.println("  Please enter yes or no.");
            }
        }
    }

    // Clears the terminal by printing blank lines (works even without ANSI)
    private void clearScreen() {
        // Try ANSI clear first, then fall back to newlines
        System.out.print("\033[H\033[2J");
        System.out.flush();
        for (int i = 0; i < 3; i++) {
            System.out.println();
        }
    }
}
