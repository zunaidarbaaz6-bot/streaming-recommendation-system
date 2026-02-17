package com.streaming.engine;

import com.streaming.model.SubscriptionPlan;
import com.streaming.model.UserPreferences;

import java.util.*;

/**
 * RecommendationEngine - Provides personalized plan recommendations.
 *
 * Weighted Scoring System (0-100 scale):
 * - Price matching:          30 points
 * - Stream count:            20 points
 * - Offline download:        15 points
 * - Ad-free preference:      20 points
 * - Video quality matching:  15 points
 *
 * Recommendation Modes:
 * - Best Value, Cheapest Plan, Premium Plan
 *
 * @author Mohammed Farhan Anwar - Group 14
 */
public class RecommendationEngine {

    private List<SubscriptionPlan> allPlans;

    // Scoring weights
    private static final int WEIGHT_PRICE   = 30;
    private static final int WEIGHT_STREAMS = 20;
    private static final int WEIGHT_OFFLINE = 15;
    private static final int WEIGHT_ADS     = 20;
    private static final int WEIGHT_QUALITY = 15;

    public RecommendationEngine(List<SubscriptionPlan> plans) {
        this.allPlans = new ArrayList<>(plans);
    }

    /**
     * Get top recommendations based on user preferences.
     * Plans are scored 0–100 based on how well they match prefs.
     *
     * @param prefs   user preferences
     * @param topN    number of recommendations to return
     * @return list of plans with scores, sorted best first
     */
    public List<Map.Entry<SubscriptionPlan, Integer>> getRecommendations(
            UserPreferences prefs, int topN) {

        List<Map.Entry<SubscriptionPlan, Integer>> scored = new ArrayList<>();

        for (SubscriptionPlan plan : allPlans) {
            int score = computeScore(plan, prefs);
            scored.add(new AbstractMap.SimpleEntry<>(plan, score));
        }

        // Sort descending by score
        scored.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        return scored.subList(0, Math.min(topN, scored.size()));
    }

    /**
     * Get the single best value plan.
     *
     * @param prefs user preferences
     * @return best matching plan or null
     */
    public SubscriptionPlan getBestValue(UserPreferences prefs) {
        List<Map.Entry<SubscriptionPlan, Integer>> recs = getRecommendations(prefs, 1);
        return recs.isEmpty() ? null : recs.get(0).getKey();
    }

    /**
     * Get cheapest plan within user's price range.
     *
     * @param maxPrice max price user will pay
     * @return cheapest eligible plan
     */
    public SubscriptionPlan getCheapestPlan(double maxPrice) {
        return allPlans.stream()
                .filter(p -> p.getPrice() <= maxPrice)
                .min(Comparator.comparingDouble(SubscriptionPlan::getPrice))
                .orElse(null);
    }

    /**
     * Get premium plan (highest quality, highest price).
     *
     * @return most premium plan
     */
    public SubscriptionPlan getPremiumPlan() {
        return allPlans.stream()
                .max(Comparator.comparingDouble(SubscriptionPlan::getPrice))
                .orElse(null);
    }

    // ─── Scoring Logic ────────────────────────────────────────────────────────

    /**
     * Compute weighted score (0-100) for how well a plan matches preferences.
     *
     * @param plan  subscription plan to score
     * @param prefs user preferences
     * @return score 0-100
     */
    private int computeScore(SubscriptionPlan plan, UserPreferences prefs) {
        int score = 0;

        // Price: 30 points if within budget
        if (plan.getPrice() <= prefs.getMaxPrice()) {
            // Bonus for cheaper plans (better value)
            double ratio = 1.0 - (plan.getPrice() / (prefs.getMaxPrice() + 0.01));
            score += (int) (WEIGHT_PRICE * (0.5 + 0.5 * ratio));
        }

        // Streams: 20 points if meets minimum
        if (plan.getStreams() >= prefs.getMinStreams()) {
            score += WEIGHT_STREAMS;
        }

        // Offline: 15 points
        if (!prefs.isNeedOffline() || plan.isOfflineDownload()) {
            score += WEIGHT_OFFLINE;
        }

        // Ad-free: 20 points
        if (!prefs.isPreferAdFree() || !plan.isHasAds()) {
            score += WEIGHT_ADS;
        }

        // Quality: 15 points
        if (prefs.getPreferredQuality().isEmpty() ||
            plan.getQuality().toLowerCase().contains(
                    prefs.getPreferredQuality().toLowerCase())) {
            score += WEIGHT_QUALITY;
        }

        return Math.min(score, 100);
    }

    /**
     * Format recommendation output string.
     *
     * @param plan  plan to format
     * @param score score achieved
     * @return formatted string
     */
    public String formatRecommendation(SubscriptionPlan plan, int score) {
        return String.format(
            "SCORE: %d/100\nSERVICE: %s\nPLAN: %s\nPRICE: $%.2f/month\n" +
            "STREAMS: %d simultaneous\nQUALITY: %s\nOFFLINE: %s\nADS: %s\n",
            score, plan.getService(), plan.getPlanName(), plan.getPrice(),
            plan.getStreams(), plan.getQuality(),
            plan.isOfflineDownload() ? "Yes" : "No",
            plan.isHasAds() ? "Yes" : "No"
        );
    }
}
