package com.lpfinder.config;

public final class AppConfig {
    public static final boolean USE_JDBC = false;
    public static final String JSON_FILE_PATH = "data/pet-data.json";

    public static final String JDBC_URL = "jdbc:mysql://localhost:3306/lost_pet_finder";
    public static final String JDBC_USER = "root";
    public static final String JDBC_PASSWORD = "password";

    private AppConfig() {
    }
}
