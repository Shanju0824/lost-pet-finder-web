package com.lpfinder.model;

import java.util.ArrayList;
import java.util.List;

public class AppState {
    private final List<UserProfile> users;
    private final List<PetReport> reports;
    private final List<Sighting> sightings;

    public AppState(List<UserProfile> users, List<PetReport> reports, List<Sighting> sightings) {
        this.users = new ArrayList<>(users);
        this.reports = new ArrayList<>(reports);
        this.sightings = new ArrayList<>(sightings);
    }

    public List<UserProfile> getUsers() {
        return users;
    }

    public List<PetReport> getReports() {
        return reports;
    }

    public List<Sighting> getSightings() {
        return sightings;
    }
}
