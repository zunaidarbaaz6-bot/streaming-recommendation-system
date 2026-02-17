package com.streaming.datastructures;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Trie Data Structure for Word Completion and Spell Checking vocabulary.
 *
 * Features:
 * - Insert words with O(m) time where m = word length
 * - Prefix-based search with O(k) time where k = prefix length
 * - Frequency tracking per word
 * - Top-N completions ranked by frequency
 *
 * @author John Rahul Vijay Raj - Group 14
 */
public class Trie {

    private TrieNode root;
    private int wordCount;

    public Trie() {
        root = new TrieNode();
        wordCount = 0;
    }

    /**
     * Insert a word into the Trie.
     * Time Complexity: O(m) where m = word length
     *
     * @param word word to insert
     */
    public void insert(String word) {
        if (word == null || word.isEmpty()) return;

        word = word.toLowerCase().trim();
        TrieNode current = root;

        for (char c : word.toCharArray()) {
            if (!current.hasChild(c)) {
                current.addChild(c);
            }
            current = current.getChild(c);
        }

        if (!current.isEndOfWord) {
            wordCount++;
        }
        current.isEndOfWord = true;
        current.word = word;
        current.frequency++;
    }

    /**
     * Search for an exact word in the Trie.
     * Time Complexity: O(m) where m = word length
     *
     * @param word word to search
     * @return true if word exists
     */
    public boolean search(String word) {
        if (word == null || word.isEmpty()) return false;

        word = word.toLowerCase().trim();
        TrieNode node = getNode(word);
        return node != null && node.isEndOfWord;
    }

    /**
     * Check if any word with given prefix exists.
     * Time Complexity: O(k) where k = prefix length
     *
     * @param prefix prefix to check
     * @return true if prefix exists
     */
    public boolean startsWith(String prefix) {
        if (prefix == null || prefix.isEmpty()) return false;
        return getNode(prefix.toLowerCase()) != null;
    }

    /**
     * Get all words with the given prefix.
     * Used for word completion / autocomplete.
     *
     * @param prefix the prefix to search
     * @return list of matching words
     */
    public List<String> getWordsWithPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) return results;

        prefix = prefix.toLowerCase().trim();
        TrieNode prefixNode = getNode(prefix);

        if (prefixNode == null) return results;

        collectWords(prefixNode, results);
        return results;
    }

    /**
     * Get Top-N word completions ranked by frequency.
     *
     * @param prefix   the prefix to search
     * @param topN     number of top suggestions
     * @return list of top-N suggested words
     */
    public List<String> getTopNCompletions(String prefix, int topN) {
        List<String> allWords = getWordsWithPrefix(prefix);

        // Sort by frequency descending
        allWords.sort((a, b) -> {
            int freqA = getFrequency(a);
            int freqB = getFrequency(b);
            return Integer.compare(freqB, freqA);
        });

        return allWords.subList(0, Math.min(topN, allWords.size()));
    }

    /**
     * Get frequency of a specific word.
     *
     * @param word the word to check
     * @return frequency count, 0 if not found
     */
    public int getFrequency(String word) {
        if (word == null) return 0;
        TrieNode node = getNode(word.toLowerCase());
        return (node != null && node.isEndOfWord) ? node.frequency : 0;
    }

    /**
     * Get all words stored in the Trie.
     *
     * @return list of all words
     */
    public List<String> getAllWords() {
        List<String> words = new ArrayList<>();
        collectWords(root, words);
        return words;
    }

    /**
     * Get total word count in Trie.
     *
     * @return number of unique words
     */
    public int getWordCount() {
        return wordCount;
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    /**
     * Navigate to the node at end of given string.
     *
     * @param str string to traverse
     * @return node at end, or null if not found
     */
    private TrieNode getNode(String str) {
        TrieNode current = root;
        for (char c : str.toCharArray()) {
            if (!current.hasChild(c)) return null;
            current = current.getChild(c);
        }
        return current;
    }

    /**
     * Recursively collect all words from a subtree.
     *
     * @param node    starting node
     * @param results list to add words to
     */
    private void collectWords(TrieNode node, List<String> results) {
        if (node.isEndOfWord && node.word != null) {
            results.add(node.word);
        }
        for (TrieNode child : node.children.values()) {
            collectWords(child, results);
        }
    }
}
