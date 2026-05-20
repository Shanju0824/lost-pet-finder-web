package com.lpfinder.repository;

import com.lpfinder.model.AppState;
import com.lpfinder.model.PetReport;
import com.lpfinder.model.PetStatus;
import com.lpfinder.model.Sighting;
import com.lpfinder.model.UserProfile;
import com.lpfinder.util.SimpleJson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonPetDataStore implements PetDataStore {
    private final Path filePath;

    public JsonPetDataStore(String filePath) {
        this.filePath = Path.of(filePath);
    }

    @Override
    public AppState load() {
        try {
            ensureFileExists();
            String rawJson = Files.readString(filePath, StandardCharsets.UTF_8);
            Object parsed = SimpleJson.parse(rawJson);
            if (!(parsed instanceof Map<?, ?> root)) {
                return emptyState();
            }

            List<UserProfile> users = loadUsers(root.get("users"));
            List<PetReport> reports = loadReports(root.get("reports"));
            List<Sighting> sightings = loadSightings(root.get("sightings"));
            return new AppState(users, reports, sightings);
        } catch (Exception ex) {
            System.out.println("Could not load JSON data. Starting with an empty store.");
            return emptyState();
        }
    }

    @Override
    public void save(AppState state) {
        try {
            ensureFileExists();
            String json = SimpleJson.stringify(Map.of(
                    "users", state.getUsers().stream().map(this::toUserMap).toList(),
                    "reports", state.getReports().stream().map(this::toReportMap).toList(),
                    "sightings", state.getSightings().stream().map(this::toSightingMap).toList()
            ));
            Files.writeString(filePath, json, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save JSON data.", ex);
        }
    }

    private void ensureFileExists() throws IOException {
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        if (!Files.exists(filePath)) {
            Files.writeString(filePath, "{\"users\":[],\"reports\":[],\"sightings\":[]}", StandardCharsets.UTF_8);
        }
    }

    private AppState emptyState() {
        return new AppState(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    private List<UserProfile> loadUsers(Object value) {
        List<UserProfile> users = new ArrayList<>();
        if (!(value instanceof List<?> items)) {
            return users;
        }

        for (Object item : items) {
            if (item instanceof Map<?, ?> map) {
                users.add(new UserProfile(
                        getString(map, "id"),
                        getString(map, "name"),
                        getString(map, "phone"),
                        getString(map, "email"),
                        getString(map, "city")
                ));
            }
        }
        return users;
    }

    private List<PetReport> loadReports(Object value) {
        List<PetReport> reports = new ArrayList<>();
        if (!(value instanceof List<?> items)) {
            return reports;
        }

        for (Object item : items) {
            if (item instanceof Map<?, ?> map) {
                reports.add(new PetReport(
                        getString(map, "id"),
                        getString(map, "ownerId"),
                        getString(map, "petName"),
                        getString(map, "species"),
                        getString(map, "breed"),
                        getString(map, "color"),
                        getString(map, "city"),
                        getString(map, "lastSeenLocation"),
                        getString(map, "lastSeenDate"),
                        getString(map, "description"),
                        getString(map, "contactPhone"),
                        getString(map, "imagePath"),
                        getDouble(map, "latitude"),
                        getDouble(map, "longitude"),
                        getStringList(map.get("tags")),
                        PetStatus.valueOf(getString(map, "status"))
                ));
            }
        }
        return reports;
    }

    private List<Sighting> loadSightings(Object value) {
        List<Sighting> sightings = new ArrayList<>();
        if (!(value instanceof List<?> items)) {
            return sightings;
        }

        for (Object item : items) {
            if (item instanceof Map<?, ?> map) {
                sightings.add(new Sighting(
                        getString(map, "id"),
                        getString(map, "reportId"),
                        getString(map, "reporterName"),
                        getString(map, "location"),
                        getString(map, "city"),
                        getString(map, "seenAt"),
                        getString(map, "notes"),
                        getInt(map, "confidenceLevel")
                ));
            }
        }
        return sightings;
    }

    private Map<String, Object> toUserMap(UserProfile user) {
        return Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "phone", user.getPhone(),
                "email", user.getEmail(),
                "city", user.getCity()
        );
    }

    private Map<String, Object> toReportMap(PetReport report) {
        Map<String, Object> reportMap = new LinkedHashMap<>();
        reportMap.put("id", report.getId());
        reportMap.put("ownerId", report.getOwnerId());
        reportMap.put("petName", report.getPetName());
        reportMap.put("species", report.getSpecies());
        reportMap.put("breed", report.getBreed());
        reportMap.put("color", report.getColor());
        reportMap.put("city", report.getCity());
        reportMap.put("lastSeenLocation", report.getLastSeenLocation());
        reportMap.put("lastSeenDate", report.getLastSeenDate());
        reportMap.put("description", report.getDescription());
        reportMap.put("contactPhone", report.getContactPhone());
        reportMap.put("imagePath", report.getImagePath());
        reportMap.put("latitude", report.getLatitude());
        reportMap.put("longitude", report.getLongitude());
        reportMap.put("tags", report.getTags());
        reportMap.put("status", report.getStatus().name());
        return reportMap;
    }

    private Map<String, Object> toSightingMap(Sighting sighting) {
        return Map.of(
                "id", sighting.getId(),
                "reportId", sighting.getReportId(),
                "reporterName", sighting.getReporterName(),
                "location", sighting.getLocation(),
                "city", sighting.getCity(),
                "seenAt", sighting.getSeenAt(),
                "notes", sighting.getNotes(),
                "confidenceLevel", sighting.getConfidenceLevel()
        );
    }

    private String getString(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private Double getDouble(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        return Double.parseDouble(String.valueOf(value));
    }

    private int getInt(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? 0 : Integer.parseInt(String.valueOf(value));
    }

    private List<String> getStringList(Object value) {
        List<String> items = new ArrayList<>();
        if (value instanceof List<?> list) {
            for (Object item : list) {
                items.add(String.valueOf(item));
            }
        }
        return items;
    }
}
