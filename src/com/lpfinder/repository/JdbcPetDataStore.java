package com.lpfinder.repository;

import com.lpfinder.model.AppState;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcPetDataStore implements PetDataStore {
    private final String jdbcUrl;
    private final String user;
    private final String password;

    public JdbcPetDataStore(String jdbcUrl, String user, String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
        verifyConnection();
    }

    @Override
    public AppState load() {
        return new AppState(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
    }

    @Override
    public void save(AppState state) {
        System.out.println("JDBC storage hook is enabled, but JSON remains the default runtime store.");
    }

    private void verifyConnection() {
        try (Connection ignored = DriverManager.getConnection(jdbcUrl, user, password)) {
            System.out.println("Connected to MySQL successfully.");
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not connect to MySQL. Check JDBC settings and driver.", ex);
        }
    }
}
