package com.streaming.algorithms;

import com.streaming.datastructures.Trie;

import java.util.List;

/**
 * WordCompletion - Autocomplete functionality using Trie.
 *
 * Provides real-time word suggestions as the user types.
 * Time Complexity: O(k) for prefix lookup where k = prefix length.
 *
 * @author John Rahul Vijay Raj - Group 14
 */
public class WordCompletion {

    private Trie trie;
    private int maxSuggestions;

    public WordCompletion() {
        this.trie           = new Trie();
        this.maxSuggestions = 10;
        loadStreamingVocabulary();
    }

    public WordCompletion(int maxSuggestions) {
        this.trie           = new Trie();
        this.maxSuggestions = maxSuggestions;
        loadStreamingVocabulary();
    }

    /**
     * Get word completion suggestions for a given prefix.
     * Returns top suggestions ranked by frequency.
     *
     * Time Complexity: O(k) where k = prefix length
     *
     * @param prefix user-typed prefix
     * @return list of suggested completions
     */
    public List<String> getSuggestions(String prefix) {
        return trie.getTopNCompletions(prefix, maxSuggestions);
    }

    /**
     * Add a word to the completion dictionary.
     *
     * @param word word to add
     */
    public void addWord(String word) {
        trie.insert(word);
    }

    /**
     * Record a word as searched (increases its frequency for ranking).
     *
     * @param word the searched word
     */
    public void recordSearch(String word) {
        if (word != null && !word.isEmpty()) {
            trie.insert(word.toLowerCase().trim());
        }
    }

    /**
     * Get dictionary size.
     *
     * @return total words in dictionary
     */
    public int getDictionarySize() {
        return trie.getWordCount();
    }

    // ─── Load Vocabulary ──────────────────────────────────────────────────────

    private void loadStreamingVocabulary() {
        String[] words = {
            // Services
            "disney", "disneyplus", "prime", "amazon", "primevideo",
            "appletv", "apple", "crave", "netflix", "hulu",
            // Plan names
            "standard", "premium", "basic", "family", "individual", "student",
            "membership", "bundle",
            // Features
            "downloads", "offline", "streaming", "quality", "uhd",
            "hdr", "dolby", "atmos", "4k", "1080p",
            // Common queries
            "cheapest", "best", "affordable", "adsfree", "ads",
            "recommendation", "compare", "upgrade", "cancel"
        };

        for (String w : words) trie.insert(w);
    }
}
