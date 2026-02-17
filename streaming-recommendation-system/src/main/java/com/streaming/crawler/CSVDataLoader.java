package com.streaming.crawler;

import com.streaming.model.SubscriptionPlan;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CSVDataLoader - Parses CSV data files for streaming subscription plans.
 *
 * Implements CSV parser with O(n) time complexity.
 * Handles malformed data with robust error handling.
 *
 * Supported services:
 * - Apple TV+, Crave, Prime Video, Disney+
 *
 * @author Ajay Kasturi - Group 14
 */
public class CSVDataLoader {

    /**
     * Load subscription plans from a CSV file.
     *
     * CSV Format: service, planName, price, streams, quality, offline, hasAds
     *
     * Time Complexity: O(n) where n = number of rows
     *
     * @param filePath path to CSV file
     * @return list of parsed SubscriptionPlan objects
     */
    public List<SubscriptionPlan> loadFromCSV(String filePath) {
        List<SubscriptionPlan> plans = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header row
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // Skip empty lines
                if (line.trim().isEmpty()) continue;

                try {
                    SubscriptionPlan plan = parseLine(line);
                    if (plan != null) plans.add(plan);
                } catch (Exception e) {
                    System.err.println("Skipping malformed row: " + line);
                }
            }

        } catch (FileNotFoundException e) {
            System.err.println("CSV file not found: " + filePath);
        } catch (IOException e) {
            System.err.println("Error reading CSV: " + e.getMessage());
        }

        System.out.println("Loaded " + plans.size() + " plans from " + filePath);
        return plans;
    }

    /**
     * Parse a single CSV line into a SubscriptionPlan.
     *
     * @param line CSV line to parse
     * @return SubscriptionPlan or null if invalid
     */
    private SubscriptionPlan parseLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 7) return null;

        String  service  = parts[0].trim();
        String  planName = parts[1].trim();
        double  price    = parsePrice(parts[2]);
        int     streams  = parseInt(parts[3]);
        String  quality  = parts[4].trim();
        boolean offline  = parseBoolean(parts[5]);
        boolean hasAds   = parseBoolean(parts[6]);

        if (service.isEmpty() || planName.isEmpty()) return null;

        return new SubscriptionPlan(service, planName, price, streams,
                                    quality, offline, hasAds);
    }

    /**
     * Parse price string to double.
     * Handles: "$9.99", "9.99", " 9.99 "
     *
     * @param priceStr price string
     * @return parsed price or 0.0
     */
    public double parsePrice(String priceStr) {
        if (priceStr == null || priceStr.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(priceStr.trim().replace("$", "").replace(",", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Parse integer string safely.
     *
     * @param intStr integer string
     * @return parsed int or 1
     */
    public int parseInt(String intStr) {
        if (intStr == null || intStr.trim().isEmpty()) return 1;
        try {
            return Integer.parseInt(intStr.trim());
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    /**
     * Parse boolean from string.
     * Handles: "true", "yes", "1", "false", "no", "0"
     *
     * @param boolStr boolean string
     * @return parsed boolean
     */
    public boolean parseBoolean(String boolStr) {
        if (boolStr == null) return false;
        String s = boolStr.trim().toLowerCase();
        return s.equals("true") || s.equals("yes") || s.equals("1");
    }

    /**
     * Generate sample CSV content for testing.
     *
     * @return sample CSV string with headers
     */
    public static String generateSampleCSV() {
        StringBuilder sb = new StringBuilder();
        sb.append("service,planName,price,streams,quality,offline,hasAds\n");
        sb.append("Disney+,Disney+ Standard,15.99,2,1080p Full HD,true,false\n");
        sb.append("Disney+,Disney+ Premium,16.99,4,4K UHD & HDR,true,false\n");
        sb.append("Prime Video,Amazon Prime Membership,9.99,3,4K UHD,true,false\n");
        sb.append("Apple TV+,Apple One Individual,22.95,6,4K HDR,true,false\n");
        sb.append("Crave,Crave Standard 4K,22.00,4,4K,true,true\n");
        return sb.toString();
    }

    /**
     * Write plans to a CSV file.
     *
     * @param plans    list of plans to write
     * @param filePath output file path
     */
    public void writeToCSV(List<SubscriptionPlan> plans, String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("service,planName,price,streams,quality,offline,hasAds");
            for (SubscriptionPlan plan : plans) {
                writer.printf("%s,%s,%.2f,%d,%s,%b,%b%n",
                        plan.getService(), plan.getPlanName(), plan.getPrice(),
                        plan.getStreams(), plan.getQuality(),
                        plan.isOfflineDownload(), plan.isHasAds());
            }
            System.out.println("Written " + plans.size() + " plans to " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + e.getMessage());
        }
    }
}
