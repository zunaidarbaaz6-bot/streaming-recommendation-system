package com.streaming.model;

/**
 * Model class for storing user preferences for plan recommendations.
 * Used by RecommendationEngine to score and rank subscription plans.
 *
 * @author Mohammed Farhan Anwar - Group 14
 */
public class UserPreferences {

    private double maxPrice;
    private int minStreams;
    private boolean needOffline;
    private boolean preferAdFree;
    private String preferredQuality;

    public UserPreferences() {
        this.maxPrice = Double.MAX_VALUE;
        this.minStreams = 1;
        this.needOffline = false;
        this.preferAdFree = false;
        this.preferredQuality = "";
    }

    public UserPreferences(double maxPrice, int minStreams,
                           boolean needOffline, boolean preferAdFree,
                           String preferredQuality) {
        this.maxPrice = maxPrice;
        this.minStreams = minStreams;
        this.needOffline = needOffline;
        this.preferAdFree = preferAdFree;
        this.preferredQuality = preferredQuality;
    }

    // Getters & Setters
    public double getMaxPrice()             { return maxPrice; }
    public void setMaxPrice(double v)       { this.maxPrice = v; }

    public int getMinStreams()              { return minStreams; }
    public void setMinStreams(int v)        { this.minStreams = v; }

    public boolean isNeedOffline()          { return needOffline; }
    public void setNeedOffline(boolean v)   { this.needOffline = v; }

    public boolean isPreferAdFree()         { return preferAdFree; }
    public void setPreferAdFree(boolean v)  { this.preferAdFree = v; }

    public String getPreferredQuality()         { return preferredQuality; }
    public void setPreferredQuality(String v)   { this.preferredQuality = v; }

    @Override
    public String toString() {
        return String.format("Prefs[maxPrice=%.2f, minStreams=%d, offline=%b, adFree=%b, quality=%s]",
                maxPrice, minStreams, needOffline, preferAdFree, preferredQuality);
    }
}
