package com.streaming.engine;

import com.streaming.model.SubscriptionPlan;

import java.util.*;

/**
 * PageRanker - Ranks subscription plans using TF-IDF algorithm.
 *
 * TF-IDF (Term Frequency - Inverse Document Frequency):
 * - TF  = (term occurrences in doc) / (total terms in doc)
 * - IDF = log(total docs / docs containing term)
 * - Score = TF × IDF
 *
 * Fallback: Simple keyword scoring (10 pts per match)
 *
 * @author Mohammed Farhan Anwar - Group 14
 */
public class PageRanker {

    private List<SubscriptionPlan> plans;
    private Map<String, Map<Integer, Double>> tfScores;
    private Map<String, Double> idfScores;

    public PageRanker(List<SubscriptionPlan> plans) {
        this.plans     = new ArrayList<>(plans);
        this.tfScores  = new HashMap<>();
        this.idfScores = new HashMap<>();
        buildIndex();
    }

    /**
     * Rank plans by relevance to given query keywords using TF-IDF.
     *
     * @param keywords search keywords
     * @return list of plans sorted by relevance score descending
     */
    public List<Map.Entry<SubscriptionPlan, Double>> rankByKeywords(String[] keywords) {
        Map<Integer, Double> scores = new HashMap<>();

        for (int i = 0; i < plans.size(); i++) {
            double score = 0.0;
            for (String keyword : keywords) {
                keyword = keyword.toLowerCase();
                double tf  = getTF(keyword, i);
                double idf = getIDF(keyword);
                score += tf * idf;
            }
            // Fallback: add simple keyword match score
            score += simpleScore(plans.get(i), keywords);
            scores.put(i, score);
        }

        // Sort by score descending
        List<Map.Entry<SubscriptionPlan, Double>> ranked = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : scores.entrySet()) {
            ranked.add(new AbstractMap.SimpleEntry<>(
                    plans.get(entry.getKey()), entry.getValue()
            ));
        }

        ranked.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return ranked;
    }

    // ─── TF-IDF Computation ───────────────────────────────────────────────────

    private void buildIndex() {
        // Compute TF for each term in each document
        for (int i = 0; i < plans.size(); i++) {
            String[] tokens = tokenize(plans.get(i).getDescription());
            Map<String, Integer> termCount = new HashMap<>();
            for (String t : tokens) {
                termCount.put(t, termCount.getOrDefault(t, 0) + 1);
            }
            for (Map.Entry<String, Integer> e : termCount.entrySet()) {
                double tf = (double) e.getValue() / tokens.length;
                tfScores.computeIfAbsent(e.getKey(), k -> new HashMap<>()).put(i, tf);
            }
        }

        // Compute IDF for each term
        int totalDocs = plans.size();
        for (String term : tfScores.keySet()) {
            int docsWithTerm = tfScores.get(term).size();
            double idf = Math.log((double) totalDocs / (docsWithTerm + 1)) + 1;
            idfScores.put(term, idf);
        }
    }

    private double getTF(String term, int docIndex) {
        Map<Integer, Double> termDocs = tfScores.get(term);
        if (termDocs == null) return 0.0;
        return termDocs.getOrDefault(docIndex, 0.0);
    }

    private double getIDF(String term) {
        return idfScores.getOrDefault(term.toLowerCase(), 0.0);
    }

    /** Simple fallback: 10 points per keyword match in description */
    private double simpleScore(SubscriptionPlan plan, String[] keywords) {
        double score = 0;
        String desc  = plan.getDescription().toLowerCase();
        for (String kw : keywords) {
            if (desc.contains(kw.toLowerCase())) score += 10;
        }
        return score;
    }

    private String[] tokenize(String text) {
        if (text == null) return new String[0];
        return text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
    }
}
