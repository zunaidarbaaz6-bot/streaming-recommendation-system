package com.streaming.engine;

import com.streaming.algorithms.SearchHistory;
import com.streaming.algorithms.SpellChecker;
import com.streaming.algorithms.WordCompletion;
import com.streaming.datastructures.InvertedIndex;
import com.streaming.model.SubscriptionPlan;

import java.util.*;

/**
 * SearchEngine - Main Facade combining all system components.
 *
 * Facade Design Pattern:
 * Provides a single, clean interface hiding the internal complexity of:
 * - Trie (word completion)
 * - HashMap (inverted index, frequency)
 * - TF-IDF (page ranking)
 * - Levenshtein (spell checking)
 *
 * Features:
 * - Multi-keyword search with AND logic
 * - Spell correction integration
 * - Search history tracking
 * - Real-time autocomplete suggestions
 * - Result ranking by relevance
 *
 * @author Mohammed Farhan Anwar (core) + All Group 14 members
 */
public class SearchEngine {

    // ─── Components ───────────────────────────────────────────────────────────
    private InvertedIndex   invertedIndex;
    private SpellChecker    spellChecker;
    private WordCompletion  wordCompletion;
    private SearchHistory   searchHistory;
    private PageRanker      pageRanker;

    public SearchEngine() {
        this.invertedIndex  = new InvertedIndex();
        this.spellChecker   = new SpellChecker();
        this.wordCompletion = new WordCompletion();
        this.searchHistory  = new SearchHistory();
        loadDefaultPlans();
        this.pageRanker = new PageRanker(invertedIndex.getAllPlans());
    }

    // ─── Public Search API ────────────────────────────────────────────────────

    /**
     * Main search method.
     * Performs spell check, records history, and returns ranked results.
     *
     * @param query the user search query
     * @return list of matching subscription plans
     */
    public List<SubscriptionPlan> search(String query) {
        if (query == null || query.isEmpty()) return new ArrayList<>();

        query = query.trim();

        // Check spelling and auto-correct
        String corrected = checkAndCorrect(query);

        // Record in search history - O(1)
        searchHistory.recordSearch(corrected);
        wordCompletion.recordSearch(corrected);

        // Split into keywords and search
        String[] keywords = corrected.toLowerCase().split("\\s+");

        List<SubscriptionPlan> results;
        if (keywords.length > 1) {
            results = invertedIndex.searchMultiple(keywords);
        } else {
            results = invertedIndex.search(keywords[0]);
        }

        // Rank results by relevance using TF-IDF
        if (!results.isEmpty()) {
            List<Map.Entry<SubscriptionPlan, Double>> ranked =
                    pageRanker.rankByKeywords(keywords);
            results.clear();
            for (Map.Entry<SubscriptionPlan, Double> e : ranked) {
                results.add(e.getKey());
            }
        }

        return results;
    }

    /**
     * Get autocomplete suggestions for a prefix.
     *
     * @param prefix typed prefix
     * @return list of word suggestions
     */
    public List<String> getAutoCompleteSuggestions(String prefix) {
        return wordCompletion.getSuggestions(prefix);
    }

    /**
     * Check spelling and return corrected query if needed.
     *
     * @param query original query
     * @return corrected query or original
     */
    public String checkAndCorrect(String query) {
        if (query == null || query.isEmpty()) return query;

        String[] words = query.split("\\s+");
        StringBuilder corrected = new StringBuilder();

        for (String word : words) {
            if (!spellChecker.isCorrect(word)) {
                String suggestion = spellChecker.autoCorrect(word);
                corrected.append(suggestion);
            } else {
                corrected.append(word);
            }
            corrected.append(" ");
        }

        return corrected.toString().trim();
    }

    /**
     * Get spelling suggestions for a word.
     *
     * @param word misspelled word
     * @return list of suggestions
     */
    public List<String> getSpellingSuggestions(String word) {
        return spellChecker.getSuggestions(word);
    }

    /**
     * Get all available plans.
     *
     * @return list of all subscription plans
     */
    public List<SubscriptionPlan> getAllPlans() {
        return invertedIndex.getAllPlans();
    }

    /**
     * Get search history statistics.
     *
     * @return formatted statistics report
     */
    public String getStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Search Engine Statistics ===\n");
        sb.append("Total Plans Indexed: ").append(invertedIndex.getPlanCount()).append("\n");
        sb.append("Dictionary Size:     ").append(invertedIndex.getUniqueWordCount()).append("\n");
        sb.append("Total Searches:      ").append(searchHistory.getTotalSearches()).append("\n");
        sb.append("Unique Searches:     ").append(searchHistory.getUniqueQueryCount()).append("\n\n");
        sb.append(searchHistory.generateStatisticsReport());
        return sb.toString();
    }

    /**
     * Get the SearchHistory component.
     *
     * @return searchHistory
     */
    public SearchHistory getSearchHistory() {
        return searchHistory;
    }

    /**
     * Get the SpellChecker component.
     *
     * @return spellChecker
     */
    public SpellChecker getSpellChecker() {
        return spellChecker;
    }

    // ─── Data Loading ─────────────────────────────────────────────────────────

    /**
     * Load all 19 subscription plans from 4 streaming services.
     * Based on data collected from official websites (November 2024).
     */
    private void loadDefaultPlans() {
        int id = 0;

        // ── Apple TV+ Plans ──────────────────────────────────────────────────
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Apple TV+", "Apple One Individual", 22.95, 6,
                "4K HDR, Dolby Vision, Dolby Atmos", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Apple TV+", "Apple One Family", 28.95, 6,
                "4K HDR, Dolby Vision, Dolby Atmos", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Apple TV+", "Apple One Premier", 44.95, 6,
                "4K HDR, Dolby Vision, Dolby Atmos", true, false));

        // ── Crave Plans ───────────────────────────────────────────────────────
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Crave", "Crave Standard 4K", 22.00, 4,
                "4K", true, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Crave", "Crave Basic", 11.99, 2,
                "1080p", false, false));

        // ── Prime Video Plans ─────────────────────────────────────────────────
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Prime Video", "Amazon Prime Membership", 9.99, 3,
                "4K UHD", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Prime Video", "Amazon Prime Membership (Monthly)", 8.25, 3,
                "4K UHD", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Prime Video", "Amazon Prime Student", 4.99, 3,
                "4K UHD", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Prime Video", "Amazon Prime Student Monthly", 4.08, 3,
                "4K UHD", true, false));

        // ── Disney+ Plans ─────────────────────────────────────────────────────
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Standard With Ads", 3.99, 2,
                "1080p Full HD", false, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Standard", 15.99, 2,
                "1080p Full HD", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Premium", 16.99, 4,
                "4K UHD & HDR", true, false));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Standard With Ads Crave", 15.75, 22,
                "Disney+: 1080p Full HD Crave: 1080p", false, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Premium Crave Package", 28.49, 44,
                "Disney+: 4K UHD & HDR", true, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Premium TSN Package", 31.99, 42,
                "Disney+: 4K UHD & HDR", true, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Standard With Ads All Bundle", 28.75, 222,
                "Disney+: 1080p Full HD Crave: 1080p", false, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Premium Crave Package Plus", 38.49, 442,
                "Disney+: 4K UHD & HDR", true, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Standard Bundle", 3.99, 2,
                "1080p Full HD", false, true));
        invertedIndex.addPlan(id++, new SubscriptionPlan(
                "Disney+", "Disney+ Premium Bundle Plus", 16.99, 4,
                "4K UHD & HDR", true, false));

        System.out.println("Loaded " + id + " subscription plans.");
    }
}
