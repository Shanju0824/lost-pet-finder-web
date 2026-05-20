package com.lpfinder.service;

import com.lpfinder.model.AppState;
import com.lpfinder.model.PetReport;
import com.lpfinder.model.PetStatus;
import com.lpfinder.model.Sighting;
import com.lpfinder.model.UserProfile;
import com.lpfinder.repository.PetDataStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class LostPetFinderService {
    private final PetDataStore dataStore;
    private final List<UserProfile> users;
    private final List<PetReport> reports;
    private final List<Sighting> sightings;

    public LostPetFinderService(PetDataStore dataStore) {
        this.dataStore = dataStore;
        AppState state = dataStore.load();
        this.users = new ArrayList<>(state.getUsers());
        this.reports = new ArrayList<>(state.getReports());
        this.sightings = new ArrayList<>(state.getSightings());
    }

    public UserProfile registerOwner(String name, String phone, String email, String city) {
        UserProfile user = new UserProfile(id(), name, phone, email, city);
        users.add(user);
        persist();
        return user;
    }

    public PetReport createLostPetReport(
            String ownerId,
            String petName,
            String species,
            String breed,
            String color,
            String city,
            String lastSeenLocation,
            String lastSeenDate,
            String description,
            String contactPhone,
            String imagePath,
            Double latitude,
            Double longitude,
            List<String> tags
    ) {
        if (users.stream().noneMatch(user -> user.getId().equals(ownerId))) {
            throw new IllegalArgumentException("Owner ID not found. Register the owner first.");
        }

        PetReport report = new PetReport(
                id(),
                ownerId,
                petName,
                species,
                breed,
                color,
                city,
                lastSeenLocation,
                lastSeenDate,
                description,
                contactPhone,
                imagePath,
                latitude,
                longitude,
                tags,
                PetStatus.LOST
        );
        reports.add(report);
        persist();
        return report;
    }

    public List<PetReport> getActiveReports() {
        return reports.stream()
                .filter(report -> report.getStatus() == PetStatus.LOST)
                .sorted(Comparator.comparing(PetReport::getLastSeenDate).reversed())
                .toList();
    }

    public List<PetReport> getAllReports() {
        return reports.stream()
                .sorted(Comparator.comparing(PetReport::getLastSeenDate).reversed())
                .toList();
    }

    public List<PetReport> searchReports(String city, String species) {
        String cityQuery = normalize(city);
        String speciesQuery = normalize(species);

        return reports.stream()
                .filter(report -> report.getStatus() == PetStatus.LOST)
                .filter(report -> cityQuery.isBlank() || normalize(report.getCity()).contains(cityQuery))
                .filter(report -> speciesQuery.isBlank() || normalize(report.getSpecies()).contains(speciesQuery))
                .toList();
    }

    public Sighting addSighting(
            String reportId,
            String reporterName,
            String location,
            String city,
            String seenAt,
            String notes,
            int confidenceLevel
    ) {
        PetReport report = findReportById(reportId);
        if (report == null) {
            throw new IllegalArgumentException("Report ID not found.");
        }

        Sighting sighting = new Sighting(
                id(),
                reportId,
                reporterName,
                location,
                city,
                seenAt,
                notes,
                confidenceLevel
        );
        sightings.add(sighting);
        persist();
        return sighting;
    }

    public boolean markPetFound(String reportId) {
        PetReport report = findReportById(reportId);
        if (report == null) {
            return false;
        }

        report.markFound();
        persist();
        return true;
    }

    public List<Sighting> getSightingsForReport(String reportId) {
        return sightings.stream()
                .filter(sighting -> sighting.getReportId().equals(reportId))
                .sorted(Comparator.comparing(Sighting::getSeenAt).reversed())
                .toList();
    }

    public List<UserProfile> getUsers() {
        return List.copyOf(users);
    }

    public UserProfile findUserById(String userId) {
        return users.stream()
                .filter(user -> user.getId().equals(userId))
                .findFirst()
                .orElse(null);
    }

    public PetReport findReportById(String reportId) {
        return reports.stream()
                .filter(report -> report.getId().equals(reportId))
                .findFirst()
                .orElse(null);
    }

    private void persist() {
        dataStore.save(new AppState(users, reports, sightings));
    }

    private String id() {
        return UUID.randomUUID().toString();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
