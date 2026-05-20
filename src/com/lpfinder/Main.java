package com.lpfinder;

import com.lpfinder.config.AppConfig;
import com.lpfinder.repository.JdbcPetDataStore;
import com.lpfinder.repository.JsonPetDataStore;
import com.lpfinder.repository.PetDataStore;
import com.lpfinder.service.LostPetFinderService;
import com.lpfinder.ui.DesktopAppFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configureLookAndFeel();
            PetDataStore store = createStore();
            LostPetFinderService service = new LostPetFinderService(store);
            DesktopAppFrame frame = new DesktopAppFrame(service);
            frame.setVisible(true);
        });
    }

    private static PetDataStore createStore() {
        if (AppConfig.USE_JDBC) {
            try {
                return new JdbcPetDataStore(
                        AppConfig.JDBC_URL,
                        AppConfig.JDBC_USER,
                        AppConfig.JDBC_PASSWORD
                );
            } catch (Exception ex) {
                System.out.println("JDBC storage unavailable. Falling back to JSON storage.");
            }
        }

        return new JsonPetDataStore(AppConfig.JSON_FILE_PATH);
    }

    private static void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
