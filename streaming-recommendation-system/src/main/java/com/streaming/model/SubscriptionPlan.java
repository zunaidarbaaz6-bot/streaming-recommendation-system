package com.streaming.model;

/**
 * Model class representing a streaming subscription plan.
 * Stores all attributes of a subscription plan including price,
 * quality, streams, and features.
 *
 * @author Group 14 - University of Windsor
 */
public class SubscriptionPlan {

    private String service;
    private String planName;
    private double price;
    private int streams;
    private String quality;
    private boolean offlineDownload;
    private boolean hasAds;
    private String description;

    public SubscriptionPlan(String service, String planName, double price,
                            int streams, String quality,
                            boolean offlineDownload, boolean hasAds) {
        this.service = service;
        this.planName = planName;
        this.price = price;
        this.streams = streams;
        this.quality = quality;
        this.offlineDownload = offlineDownload;
        this.hasAds = hasAds;
        this.description = buildDescription();
    }

    private String buildDescription() {
        return service + " " + planName + " price " + price +
               " streams " + streams + " quality " + quality +
               (offlineDownload ? " offline downloads" : "") +
               (hasAds ? " with ads" : " ad free");
    }

    // Getters
    public String getService()          { return service; }
    public String getPlanName()         { return planName; }
    public double getPrice()            { return price; }
    public int getStreams()             { return streams; }
    public String getQuality()          { return quality; }
    public boolean isOfflineDownload()  { return offlineDownload; }
    public boolean isHasAds()           { return hasAds; }
    public String getDescription()      { return description; }

    @Override
    public String toString() {
        return String.format("[%s] %s - $%.2f/month | %d streams | %s | Offline: %s | Ads: %s",
                service, planName, price, streams, quality,
                offlineDownload ? "Yes" : "No",
                hasAds ? "Yes" : "No");
    }
}
