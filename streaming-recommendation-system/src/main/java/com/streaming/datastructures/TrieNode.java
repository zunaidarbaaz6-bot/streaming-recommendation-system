package com.streaming.datastructures;

import java.util.HashMap;
import java.util.Map;

/**
 * TrieNode - individual node in the Trie data structure.
 * Each node stores children characters, end-of-word flag, and word frequency.
 *
 * Time Complexity: O(1) per child lookup using HashMap
 *
 * @author John Rahul Vijay Raj - Group 14
 */
public class TrieNode {

    /** Child nodes mapped by character */
    public Map<Character, TrieNode> children;

    /** Marks if this node completes a word */
    public boolean isEndOfWord;

    /** Frequency count for this word */
    public int frequency;

    /** The complete word stored at this node (only set when isEndOfWord = true) */
    public String word;

    public TrieNode() {
        children = new HashMap<>();
        isEndOfWord = false;
        frequency = 0;
        word = null;
    }

    /**
     * Check if a child with the given character exists
     * @param c character to check
     * @return true if child exists
     */
    public boolean hasChild(char c) {
        return children.containsKey(c);
    }

    /**
     * Get child node for given character
     * @param c character key
     * @return child TrieNode or null
     */
    public TrieNode getChild(char c) {
        return children.get(c);
    }

    /**
     * Add a child node for the given character
     * @param c character key
     * @return newly created child node
     */
    public TrieNode addChild(char c) {
        TrieNode child = new TrieNode();
        children.put(c, child);
        return child;
    }
}
