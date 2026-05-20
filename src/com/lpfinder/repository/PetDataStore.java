package com.lpfinder.repository;

import com.lpfinder.model.AppState;

public interface PetDataStore {
    AppState load();
    void save(AppState state);
}
