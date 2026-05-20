package com.lpfinder.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PetReport {
    private final String id;
    private final String ownerId;
    private final String petName;
    private final String species;
    private final String breed;
    private final String color;
    private final String city;
    private final String lastSeenLocation;
    private final String lastSeenDate;
    private final String description;
    private final String contactPhone;
    private final String imagePath;
    private final Double latitude;
    private final Double longitude;
    private final List<String> tags;
    private PetStatus status;

    public PetReport(
            String id,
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
            List<String> tags,
            PetStatus status
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.petName = petName;
        this.species = species;
        this.breed = breed;
        this.color = color;
        this.city = city;
        this.lastSeenLocation = lastSeenLocation;
        this.lastSeenDate = lastSeenDate;
        this.description = description;
        this.contactPhone = contactPhone;
        this.imagePath = imagePath;
        this.latitude = latitude;
        this.longitude = longitude;
        this.tags = new ArrayList<>(tags);
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getPetName() {
        return petName;
    }

    public String getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public String getColor() {
        return color;
    }

    public String getCity() {
        return city;
    }

    public String getLastSeenLocation() {
        return lastSeenLocation;
    }

    public String getLastSeenDate() {
        return lastSeenDate;
    }

    public String getDescription() {
        return description;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public List<String> getTags() {
        return Collections.unmodifiableList(tags);
    }

    public PetStatus getStatus() {
        return status;
    }

    public void markFound() {
        this.status = PetStatus.FOUND;
    }
}
