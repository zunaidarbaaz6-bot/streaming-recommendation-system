package com.streaming.algorithms;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * SearchHistory - Tracks user search queries with frequency and timestamps.
 *
 * Implementation: HashMap-based frequency tracking
 * Time Complexity: O(1) average for insertion and lookup
 *
 * Features:
 * - HashMap-based frequency counting for each search term
 * - Timestamp tracking for every search
 * - Statistics: total searches, unique queries, top searched terms
 * - Full search history log with timestamps
 *
 * @author M A Zunaid Arbaaz - Group 14 (University of Windsor)
 */
public class SearchHistory {

    /** word → frequency count */
    private Map<String, Integer> frequencyMap;

    /** Ordered list of all searches with timestamps */
    private List<SearchEntry> searchLog;

    /** Formatter for timestamps */
    private DateTimeFormatter formatter;

    public SearchHistory() {
        frequencyMap = new HashMap<>();
        searchLog    = new ArrayList<>();
        formatter    = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    }

    // ─── Core Methods ─────────────────────────────────────────────────────────

    /**
     * Record a search query.
     * Updates frequency map and appends to search log.
     *
     * Time Complexity: O(1) average (HashMap insertion)
     *
     * @param query the search term entered by user
     */
    public void recordSearch(String query) {
        if (query == null || query.isEmpty()) return;

        query = query.toLowerCase().trim();

        // Update frequency map - O(1) average
        frequencyMap.put(query, frequencyMap.getOrDefault(query, 0) + 1);

        // Append to log with timestamp
        searchLog.add(new SearchEntry(query, LocalDateTime.now()));
    }

    /**
     * Get frequency of a specific search term.
     *
     * Time Complexity: O(1) average
     *
     * @param query search term to check
     * @return number of times searched, 0 if never
     */
    public int getFrequency(String query) {
        if (query == null) return 0;
        return frequencyMap.getOrDefault(query.toLowerCase().trim(), 0);
    }

    /**
     * Get total number of searches performed.
     *
     * @return total search count
     */
    public int getTotalSearches() {
        return searchLog.size();
    }

    /**
     * Get number of unique search queries.
     *
     * @return unique query count
     */
    public int getUniqueQueryCount() {
        return frequencyMap.size();
    }

    /**
     * Get top N most searched terms, sorted by frequency descending.
     *
     * @param n number of top terms to return
     * @return list of [term, frequency] pairs
     */
    public List<Map.Entry<String, Integer>> getTopSearched(int n) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(frequencyMap.entrySet());

        // Sort by frequency descending
        entries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        return entries.subList(0, Math.min(n, entries.size()));
    }

    /**
     * Get full search history log (all entries with timestamps).
     *
     * @return unmodifiable list of search entries
     */
    public List<SearchEntry> getSearchLog() {
        return Collections.unmodifiableList(searchLog);
    }

    /**
     * Get recent N search entries.
     *
     * @param n number of recent searches to return
     * @return list of recent SearchEntry objects
     */
    public List<SearchEntry> getRecentSearches(int n) {
        int size = searchLog.size();
        int from = Math.max(0, size - n);
        return searchLog.subList(from, size);
    }

    /**
     * Check if a query has been searched before.
     *
     * @param query the query to check
     * @return true if query exists in history
     */
    public boolean hasBeenSearched(String query) {
        if (query == null) return false;
        return frequencyMap.containsKey(query.toLowerCase().trim());
    }

    /**
     * Clear all search history.
     */
    public void clearHistory() {
        frequencyMap.clear();
        searchLog.clear();
    }

    /**
     * Get all frequency data as unmodifiable map.
     *
     * @return map of query → frequency
     */
    public Map<String, Integer> getFrequencyMap() {
        return Collections.unmodifiableMap(frequencyMap);
    }

    // ─── Statistics & Reports ─────────────────────────────────────────────────

    /**
     * Generate comprehensive search statistics report.
     *
     * @return formatted statistics string
     */
    public String generateStatisticsReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Search History Report ===\n");
        sb.append("Total Searches:   ").append(getTotalSearches()).append("\n");
        sb.append("Unique Queries:   ").append(getUniqueQueryCount()).append("\n\n");

        sb.append("Top 10 Most Searched:\n");
        List<Map.Entry<String, Integer>> top10 = getTopSearched(10);
        for (int i = 0; i < top10.size(); i++) {
            sb.append(String.format("  %d. \"%s\" - %d times\n",
                    i + 1, top10.get(i).getKey(), top10.get(i).getValue()));
        }

        sb.append("\nRecent Searches (last 5):\n");
        List<SearchEntry> recent = getRecentSearches(5);
        for (SearchEntry entry : recent) {
            sb.append(String.format("  [%s] \"%s\"\n",
                    entry.getTimestamp().format(formatter), entry.getQuery()));
        }

        return sb.toString();
    }

    // ─── Inner Class ──────────────────────────────────────────────────────────

    /**
     * Represents a single search entry with query and timestamp.
     */
    public static class SearchEntry {
        private final String query;
        private final LocalDateTime timestamp;

        public SearchEntry(String query, LocalDateTime timestamp) {
            this.query     = query;
            this.timestamp = timestamp;
        }

        public String getQuery()            { return query; }
        public LocalDateTime getTimestamp() { return timestamp; }

        @Override
        public String toString() {
            return String.format("[%s] \"%s\"",
                    timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")), query);
        }
    }
}
