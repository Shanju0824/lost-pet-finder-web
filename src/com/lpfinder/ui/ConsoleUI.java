package com.lpfinder.ui;

import com.lpfinder.model.PetReport;
import com.lpfinder.model.Sighting;
import com.lpfinder.model.UserProfile;
import com.lpfinder.service.LostPetFinderService;
import com.lpfinder.util.Ansi;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final LostPetFinderService service;
    private final Scanner scanner;

    public ConsoleUI(LostPetFinderService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        while (running) {
            printHeader();
            System.out.println("1. Register pet owner");
            System.out.println("2. Create lost pet report");
            System.out.println("3. View active reports");
            System.out.println("4. Search reports");
            System.out.println("5. Add sighting");
            System.out.println("6. View sightings for a report");
            System.out.println("7. Mark pet as found");
            System.out.println("8. Exit");

            String choice = prompt("Choose an option");
            try {
                switch (choice) {
                    case "1" -> registerOwner();
                    case "2" -> createReport();
                    case "3" -> viewActiveReports();
                    case "4" -> searchReports();
                    case "5" -> addSighting();
                    case "6" -> viewSightings();
                    case "7" -> markFound();
                    case "8" -> running = false;
                    default -> printError("Invalid choice. Please try again.");
                }
            } catch (Exception ex) {
                printError(ex.getMessage());
            }

            if (running) {
                prompt("Press Enter to continue");
            }
        }

        System.out.println(Ansi.success("Thanks for helping reunite pets with their families."));
    }

    private void registerOwner() {
        System.out.println(Ansi.info("Register Pet Owner"));
        UserProfile user = service.registerOwner(
                prompt("Name"),
                prompt("Phone"),
                prompt("Email"),
                prompt("City")
        );
        System.out.println(Ansi.success("Owner registered with ID: " + user.getId()));
    }

    private void createReport() {
        System.out.println(Ansi.info("Create Lost Pet Report"));
        if (!listOwners()) {
            return;
        }
        String ownerId = prompt("Owner ID");
        List<String> tags = Arrays.stream(prompt("Tags (comma separated)").split(","))
                .map(String::trim)
                .filter(tag -> !tag.isBlank())
                .toList();

        Double latitude = parseOptionalDouble(prompt("Latitude (optional)"));
        Double longitude = parseOptionalDouble(prompt("Longitude (optional)"));

        PetReport report = service.createLostPetReport(
                ownerId,
                prompt("Pet name"),
                prompt("Species"),
                prompt("Breed"),
                prompt("Color"),
                prompt("City"),
                prompt("Last seen location"),
                prompt("Last seen date (YYYY-MM-DD)"),
                prompt("Description"),
                prompt("Contact phone"),
                prompt("Image path"),
                latitude,
                longitude,
                tags
        );
        System.out.println(Ansi.success("Lost pet report created with ID: " + report.getId()));
    }

    private void viewActiveReports() {
        System.out.println(Ansi.info("Active Lost Pet Reports"));
        List<PetReport> reports = service.getActiveReports();
        if (reports.isEmpty()) {
            printWarning("No active reports found.");
            return;
        }

        for (PetReport report : reports) {
            printReport(report);
        }
    }

    private void searchReports() {
        System.out.println(Ansi.info("Search Reports"));
        List<PetReport> results = service.searchReports(
                prompt("City (leave blank for all)"),
                prompt("Species (leave blank for all)")
        );
        if (results.isEmpty()) {
            printWarning("No matching reports found.");
            return;
        }

        for (PetReport report : results) {
            printReport(report);
        }
    }

    private void addSighting() {
        System.out.println(Ansi.info("Add Sighting"));
        viewActiveReports();
        Sighting sighting = service.addSighting(
                prompt("Report ID"),
                prompt("Reporter name"),
                prompt("Location"),
                prompt("City"),
                prompt("Seen at (YYYY-MM-DD HH:MM)"),
                prompt("Notes"),
                Integer.parseInt(prompt("Confidence level (1-10)"))
        );
        System.out.println(Ansi.success("Sighting added with ID: " + sighting.getId()));
    }

    private void viewSightings() {
        System.out.println(Ansi.info("View Sightings"));
        String reportId = prompt("Report ID");
        List<Sighting> sightings = service.getSightingsForReport(reportId);
        if (sightings.isEmpty()) {
            printWarning("No sightings available for that report.");
            return;
        }

        for (Sighting sighting : sightings) {
            System.out.println(Ansi.highlight("Sighting ID: " + sighting.getId()));
            System.out.println("Reporter: " + sighting.getReporterName());
            System.out.println("Location: " + sighting.getLocation() + ", " + sighting.getCity());
            System.out.println("Seen At: " + sighting.getSeenAt());
            System.out.println("Confidence: " + sighting.getConfidenceLevel() + "/10");
            System.out.println("Notes: " + sighting.getNotes());
            System.out.println("----------------------------------------");
        }
    }

    private void markFound() {
        System.out.println(Ansi.info("Mark Pet As Found"));
        viewActiveReports();
        boolean updated = service.markPetFound(prompt("Report ID"));
        if (updated) {
            System.out.println(Ansi.success("The pet report was marked as FOUND."));
        } else {
            printError("Report ID not found.");
        }
    }

    private boolean listOwners() {
        List<UserProfile> users = service.getUsers();
        if (users.isEmpty()) {
            printWarning("No owners found. Register an owner first.");
            return false;
        }

        for (UserProfile user : users) {
            System.out.println(user.getId() + " | " + user.getName() + " | " + user.getCity() + " | " + user.getPhone());
        }
        return true;
    }

    private void printReport(PetReport report) {
        System.out.println(Ansi.highlight("Report ID: " + report.getId()));
        System.out.println("Pet: " + report.getPetName() + " (" + report.getSpecies() + ")");
        System.out.println("Breed: " + report.getBreed());
        System.out.println("Color: " + report.getColor());
        System.out.println("City: " + report.getCity());
        System.out.println("Last Seen: " + report.getLastSeenLocation() + " on " + report.getLastSeenDate());
        System.out.println("Contact: " + report.getContactPhone());
        System.out.println("Description: " + report.getDescription());
        System.out.println("Tags: " + String.join(", ", report.getTags()));
        if (!report.getImagePath().isBlank()) {
            System.out.println("Image: " + report.getImagePath());
        }
        if (report.getLatitude() != null && report.getLongitude() != null) {
            System.out.println("Coordinates: " + report.getLatitude() + ", " + report.getLongitude());
        }
        System.out.println("Status: " + report.getStatus());
        System.out.println("----------------------------------------");
    }

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    private Double parseOptionalDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Double.parseDouble(value);
    }

    private void printHeader() {
        System.out.println();
        System.out.println(Ansi.banner("Lost Pet Finder"));
        System.out.println(Ansi.muted("Help people report lost pets and crowdsource sightings."));
        System.out.println();
    }

    private void printError(String message) {
        System.out.println(Ansi.error("Error: " + message));
    }

    private void printWarning(String message) {
        System.out.println(Ansi.warning(message));
    }
}
