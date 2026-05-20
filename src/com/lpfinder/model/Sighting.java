package com.lpfinder.model;

public class Sighting {
    private final String id;
    private final String reportId;
    private final String reporterName;
    private final String location;
    private final String city;
    private final String seenAt;
    private final String notes;
    private final int confidenceLevel;

    public Sighting(
            String id,
            String reportId,
            String reporterName,
            String location,
            String city,
            String seenAt,
            String notes,
            int confidenceLevel
    ) {
        this.id = id;
        this.reportId = reportId;
        this.reporterName = reporterName;
        this.location = location;
        this.city = city;
        this.seenAt = seenAt;
        this.notes = notes;
        this.confidenceLevel = confidenceLevel;
    }

    public String getId() {
        return id;
    }

    public String getReportId() {
        return reportId;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getLocation() {
        return location;
    }

    public String getCity() {
        return city;
    }

    public String getSeenAt() {
        return seenAt;
    }

    public String getNotes() {
        return notes;
    }

    public int getConfidenceLevel() {
        return confidenceLevel;
    }
}
