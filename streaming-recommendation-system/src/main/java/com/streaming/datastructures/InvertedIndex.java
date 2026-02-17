package com.streaming.datastructures;

import com.streaming.model.SubscriptionPlan;

import java.util.*;

/**
 * HashMap-based Inverted Index for fast keyword search.
 *
 * Maps each word → Set of plan IDs where it appears.
 * Achieves O(1) average lookup time.
 *
 * Features:
 * - Index subscription plans by keywords
 * - O(1) keyword lookup
 * - Multi-keyword AND search support
 * - 83 unique words indexed
 *
 * @author Naga Sai Bharath Potla - Group 14
 */
public class InvertedIndex {

    /** word → set of plan IDs */
    private Map<String, Set<Integer>> index;

    /** plan ID → SubscriptionPlan */
    private Map<Integer, SubscriptionPlan> plans;

    /** Total unique words indexed */
    private int uniqueWordCount;

    public InvertedIndex() {
        index = new HashMap<>();
        plans = new HashMap<>();
        uniqueWordCount = 0;
    }

    /**
     * Add a subscription plan to the index.
     * Tokenizes the plan description and indexes each word.
     *
     * Time Complexity: O(n) where n = number of words in description
     *
     * @param planId unique identifier for the plan
     * @param plan   the subscription plan to index
     */
    public void addPlan(int planId, SubscriptionPlan plan) {
        plans.put(planId, plan);

        // Tokenize and index the description
        String[] tokens = tokenize(plan.getDescription());
        for (String token : tokens) {
            if (!token.isEmpty()) {
                if (!index.containsKey(token)) {
                    index.put(token, new HashSet<>());
                    uniqueWordCount++;
                }
                index.get(token).add(planId);
            }
        }

        // Also index service name and plan name individually
        indexField(planId, plan.getService());
        indexField(planId, plan.getPlanName());
        indexField(planId, plan.getQuality());
    }

    /**
     * Search for plans containing a single keyword.
     * Time Complexity: O(1) average
     *
     * @param keyword keyword to search
     * @return list of matching subscription plans
     */
    public List<SubscriptionPlan> search(String keyword) {
        List<SubscriptionPlan> results = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) return results;

        keyword = keyword.toLowerCase().trim();
        Set<Integer> planIds = index.getOrDefault(keyword, new HashSet<>());

        for (int id : planIds) {
            if (plans.containsKey(id)) {
                results.add(plans.get(id));
            }
        }
        return results;
    }

    /**
     * Multi-keyword AND search - returns plans containing ALL keywords.
     * Time Complexity: O(k) where k = number of keywords
     *
     * @param keywords array of keywords
     * @return list of plans matching all keywords
     */
    public List<SubscriptionPlan> searchMultiple(String[] keywords) {
        if (keywords == null || keywords.length == 0) return new ArrayList<>();

        // Start with result set from first keyword
        Set<Integer> resultIds = new HashSet<>(
                index.getOrDefault(keywords[0].toLowerCase(), new HashSet<>())
        );

        // Intersect with each subsequent keyword (AND logic)
        for (int i = 1; i < keywords.length; i++) {
            Set<Integer> keywordIds = index.getOrDefault(
                    keywords[i].toLowerCase(), new HashSet<>()
            );
            resultIds.retainAll(keywordIds);
        }

        List<SubscriptionPlan> results = new ArrayList<>();
        for (int id : resultIds) {
            if (plans.containsKey(id)) {
                results.add(plans.get(id));
            }
        }
        return results;
    }

    /**
     * Get all indexed words.
     *
     * @return set of all keywords in index
     */
    public Set<String> getAllIndexedWords() {
        return Collections.unmodifiableSet(index.keySet());
    }

    /**
     * Get total number of plans indexed.
     *
     * @return plan count
     */
    public int getPlanCount() {
        return plans.size();
    }

    /**
     * Get unique word count in index.
     *
     * @return unique word count
     */
    public int getUniqueWordCount() {
        return uniqueWordCount;
    }

    /**
     * Get all indexed plans.
     *
     * @return list of all subscription plans
     */
    public List<SubscriptionPlan> getAllPlans() {
        return new ArrayList<>(plans.values());
    }

    /**
     * Get plan by ID.
     *
     * @param id plan ID
     * @return SubscriptionPlan or null
     */
    public SubscriptionPlan getPlanById(int id) {
        return plans.get(id);
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private String[] tokenize(String text) {
        if (text == null) return new String[0];
        return text.toLowerCase()
                   .replaceAll("[^a-z0-9\\s]", " ")
                   .split("\\s+");
    }

    private void indexField(int planId, String field) {
        if (field == null || field.isEmpty()) return;
        String[] tokens = tokenize(field);
        for (String token : tokens) {
            if (!token.isEmpty()) {
                index.computeIfAbsent(token, k -> {
                    uniqueWordCount++;
                    return new HashSet<>();
                }).add(planId);
            }
        }
    }
}
