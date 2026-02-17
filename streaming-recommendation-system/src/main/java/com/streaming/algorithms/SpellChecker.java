package com.streaming.algorithms;

import com.streaming.datastructures.Trie;

import java.util.ArrayList;
import java.util.List;

/**
 * SpellChecker using Levenshtein Edit Distance Algorithm.
 *
 * Implementation: Dynamic Programming approach
 * Time Complexity:  O(m × n) where m, n = word lengths
 * Space Complexity: O(m × n)
 * Max Edit Distance: 2 (configurable)
 *
 * Features:
 * - Suggest closest matching words for misspelled input
 * - Auto-correction selecting the closest match
 * - Vocabulary stored in Trie for fast lookup
 *
 * @author M A Zunaid Arbaaz - Group 14 (University of Windsor)
 */
public class SpellChecker {

    private Trie vocabulary;
    private int maxEditDistance;

    public SpellChecker() {
        this.vocabulary = new Trie();
        this.maxEditDistance = 2;
        loadDefaultVocabulary();
    }

    public SpellChecker(int maxEditDistance) {
        this.vocabulary = new Trie();
        this.maxEditDistance = maxEditDistance;
        loadDefaultVocabulary();
    }

    // ─── Core Algorithm ───────────────────────────────────────────────────────

    /**
     * Compute Levenshtein Edit Distance between two strings.
     *
     * Uses Dynamic Programming (bottom-up tabulation).
     * Considers: insertions, deletions, and substitutions.
     *
     * Time Complexity:  O(m × n)
     * Space Complexity: O(m × n)
     *
     * @param word1 first word
     * @param word2 second word
     * @return minimum edit distance
     */
    public int computeEditDistance(String word1, String word2) {
        if (word1 == null || word2 == null) return Integer.MAX_VALUE;

        word1 = word1.toLowerCase();
        word2 = word2.toLowerCase();

        int m = word1.length();
        int n = word2.length();

        // dp[i][j] = edit distance between word1[0..i] and word2[0..j]
        int[][] dp = new int[m + 1][n + 1];

        // Base cases: empty string transformations
        for (int i = 0; i <= m; i++) dp[i][0] = i;  // delete all chars
        for (int j = 0; j <= n; j++) dp[0][j] = j;  // insert all chars

        // Fill DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (word1.charAt(i - 1) == word2.charAt(j - 1)) {
                    // Characters match - no operation needed
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    // Minimum of: delete, insert, substitute
                    dp[i][j] = 1 + Math.min(
                            dp[i - 1][j],       // delete from word1
                            Math.min(
                                    dp[i][j - 1],   // insert into word1
                                    dp[i - 1][j - 1] // substitute
                            )
                    );
                }
            }
        }

        return dp[m][n];
    }

    // ─── Spell Check Methods ──────────────────────────────────────────────────

    /**
     * Check if a word is spelled correctly.
     *
     * @param word word to check
     * @return true if word exists in vocabulary
     */
    public boolean isCorrect(String word) {
        if (word == null || word.isEmpty()) return false;
        return vocabulary.search(word.toLowerCase().trim());
    }

    /**
     * Get spelling suggestions for a misspelled word.
     * Returns words within maxEditDistance.
     *
     * @param misspelledWord the misspelled input word
     * @return list of suggested correct words
     */
    public List<String> getSuggestions(String misspelledWord) {
        List<String> suggestions = new ArrayList<>();
        if (misspelledWord == null || misspelledWord.isEmpty()) return suggestions;

        misspelledWord = misspelledWord.toLowerCase().trim();

        // Get all vocabulary words and compute edit distance
        List<String> allWords = vocabulary.getAllWords();

        for (String vocabWord : allWords) {
            int distance = computeEditDistance(misspelledWord, vocabWord);
            if (distance <= maxEditDistance && distance > 0) {
                suggestions.add(vocabWord);
            }
        }

        // Sort by edit distance ascending (closest match first)
        final String finalWord = misspelledWord;
        suggestions.sort((a, b) -> {
            int distA = computeEditDistance(finalWord, a);
            int distB = computeEditDistance(finalWord, b);
            return Integer.compare(distA, distB);
        });

        return suggestions;
    }

    /**
     * Auto-correct: returns the single closest matching word.
     *
     * @param misspelledWord the misspelled word
     * @return best correction, or original word if no match found
     */
    public String autoCorrect(String misspelledWord) {
        if (isCorrect(misspelledWord)) return misspelledWord;

        List<String> suggestions = getSuggestions(misspelledWord);
        if (suggestions.isEmpty()) return misspelledWord;

        return suggestions.get(0); // Closest match
    }

    /**
     * Add a new word to the vocabulary.
     *
     * @param word word to add
     */
    public void addToVocabulary(String word) {
        if (word != null && !word.isEmpty()) {
            vocabulary.insert(word.toLowerCase().trim());
        }
    }

    /**
     * Get vocabulary size.
     *
     * @return number of words in vocabulary
     */
    public int getVocabularySize() {
        return vocabulary.getWordCount();
    }

    /**
     * Get max edit distance setting.
     *
     * @return maxEditDistance
     */
    public int getMaxEditDistance() {
        return maxEditDistance;
    }

    // ─── Vocabulary Setup ─────────────────────────────────────────────────────

    /**
     * Load default streaming-domain vocabulary.
     * Includes service names, plan names, and common search terms.
     */
    private void loadDefaultVocabulary() {
        // Streaming services
        String[] services = {
            "disney", "prime", "video", "amazon", "apple", "crave", "netflix",
            "hulu", "hbo", "peacock", "paramount", "discovery", "espn"
        };

        // Plan types
        String[] planTypes = {
            "standard", "premium", "basic", "family", "student", "individual",
            "membership", "plan", "subscription", "bundle", "trial"
        };

        // Features
        String[] features = {
            "streaming", "offline", "download", "quality", "uhd", "hdr",
            "dolby", "atmos", "vision", "fullhd", "resolution", "streams",
            "simultaneous", "devices", "ads", "free", "advert", "commercial"
        };

        // Quality terms
        String[] quality = {
            "4k", "1080p", "720p", "1080", "4kuhd", "fullhd", "hd",
            "ultrahd", "definition", "high", "ultra"
        };

        // Common search words
        String[] common = {
            "cheap", "best", "affordable", "value", "money", "price",
            "cost", "monthly", "annual", "yearly", "cancel", "upgrade",
            "downgrade", "compare", "recommendation", "suggest", "show",
            "movie", "series", "watch", "entertainment"
        };

        for (String w : services)  vocabulary.insert(w);
        for (String w : planTypes) vocabulary.insert(w);
        for (String w : features)  vocabulary.insert(w);
        for (String w : quality)   vocabulary.insert(w);
        for (String w : common)    vocabulary.insert(w);
    }
}
