// WordBank.java
// Manages the list of valid Wordle words.
// Loads from words.txt; falls back to a hardcoded list if the file is missing.

import java.util.ArrayList;
import java.util.Random;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class WordBank {

    private ArrayList<String> wordList;
    private Random random;

    // Constructor: tries to load words from words.txt, uses backup if that fails
    public WordBank() {
        wordList = new ArrayList<String>();
        random   = new Random();
        loadWords();
    }

    // Reads each line of words.txt into the word list
    private void loadWords() {
        try {
            File wordFile = new File("words.txt");
            Scanner fileScanner = new Scanner(wordFile);
            while (fileScanner.hasNextLine()) {
                String word = fileScanner.nextLine().trim().toLowerCase();
                if (word.length() == 5 && word.matches("[a-z]+")) {
                    wordList.add(word);
                }
            }
            fileScanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("words.txt not found — using built-in word list.");
            loadBackupWords();
        }
    }

    // Hardcoded backup list used only when words.txt cannot be read
    private void loadBackupWords() {
        String[] backup = {
            "apple", "beach", "chair", "dance", "earth",
            "flame", "grace", "happy", "juice", "knife",
            "lemon", "music", "night", "ocean", "paint",
            "queen", "river", "sugar", "train", "voice",
            "watch", "yield", "zebra", "blend", "brave",
            "bread", "break", "brick", "bride", "brief",
            "bring", "brown", "brush", "build", "built",
            "cabin", "candy", "carry", "catch", "cause",
            "chain", "charm", "chart", "chase", "cheap",
            "check", "chest", "child", "civil", "claim",
            "clean", "clear", "clerk", "climb", "close"
        };
        for (String word : backup) {
            wordList.add(word);
        }
    }

    // Picks and returns a random word from the word list
    public String getRandomWord() {
        int index = random.nextInt(wordList.size());
        return wordList.get(index);
    }

    // Returns true if the given word exists in the word list (linear search)
    public boolean isValidWord(String word) {
        String lower = word.toLowerCase();
        for (int i = 0; i < wordList.size(); i++) {
            if (wordList.get(i).equals(lower)) {
                return true;
            }
        }
        return false;
    }

    // Returns the total number of words loaded
    public int getWordCount() {
        return wordList.size();
    }
}
