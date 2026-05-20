package com.lpfinder.ui;

import com.lpfinder.model.PetReport;
import com.lpfinder.model.PetStatus;
import com.lpfinder.model.Sighting;
import com.lpfinder.model.UserProfile;
import com.lpfinder.service.LostPetFinderService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DesktopAppFrame extends JFrame {
    private static final Color INK = new Color(24, 28, 39);
    private static final Color ACCENT = new Color(36, 125, 255);
    private static final Color SOFT = new Color(244, 247, 251);
    private static final DateTimeFormatter SIGHTING_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LostPetFinderService service;
    private final DefaultTableModel reportTableModel;
    private final JTable reportTable;
    private final JTextArea reportDetailsArea;
    private final JTextArea sightingsArea;
    private final JLabel statsLabel;
    private final JTextField searchCityField;
    private final JTextField searchSpeciesField;

    private final JTextField ownerNameField;
    private final JTextField ownerPhoneField;
    private final JTextField ownerEmailField;
    private final JTextField ownerCityField;

    private final JComboBox<OwnerOption> ownerDropdown;
    private final JTextField petNameField;
    private final JTextField speciesField;
    private final JTextField breedField;
    private final JTextField colorField;
    private final JTextField reportCityField;
    private final JTextField lastSeenLocationField;
    private final JTextField lastSeenDateField;
    private final JTextField contactPhoneField;
    private final JTextField imagePathField;
    private final JTextField latitudeField;
    private final JTextField longitudeField;
    private final JTextField tagsField;
    private final JTextArea descriptionArea;

    private final JTextField sightingReporterField;
    private final JTextField sightingLocationField;
    private final JTextField sightingCityField;
    private final JTextField sightingConfidenceField;
    private final JTextArea sightingNotesArea;

    private List<PetReport> visibleReports;

    public DesktopAppFrame(LostPetFinderService service) {
        this.service = service;
        this.visibleReports = new ArrayList<>();
        this.reportTableModel = new DefaultTableModel(new Object[]{"Pet", "Species", "City", "Last Seen", "Status", "Report ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.reportTable = new JTable(reportTableModel);
        this.reportDetailsArea = createReadOnlyArea();
        this.sightingsArea = createReadOnlyArea();
        this.statsLabel = new JLabel();
        this.searchCityField = new JTextField();
        this.searchSpeciesField = new JTextField();

        this.ownerNameField = new JTextField();
        this.ownerPhoneField = new JTextField();
        this.ownerEmailField = new JTextField();
        this.ownerCityField = new JTextField();

        this.ownerDropdown = new JComboBox<>();
        this.petNameField = new JTextField();
        this.speciesField = new JTextField();
        this.breedField = new JTextField();
        this.colorField = new JTextField();
        this.reportCityField = new JTextField();
        this.lastSeenLocationField = new JTextField();
        this.lastSeenDateField = new JTextField(LocalDate.now().toString());
        this.contactPhoneField = new JTextField();
        this.imagePathField = new JTextField();
        this.latitudeField = new JTextField();
        this.longitudeField = new JTextField();
        this.tagsField = new JTextField();
        this.descriptionArea = new JTextArea(4, 20);

        this.sightingReporterField = new JTextField();
        this.sightingLocationField = new JTextField();
        this.sightingCityField = new JTextField();
        this.sightingConfidenceField = new JTextField("7");
        this.sightingNotesArea = new JTextArea(4, 20);

        buildUi();
        refreshOwnerDropdown();
        refreshReports(service.getAllReports());
    }

    private void buildUi() {
        setTitle("Lost Pet Finder");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1280, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(16, 16));

        JPanel shell = new JPanel(new BorderLayout(16, 16));
        shell.setBackground(SOFT);
        shell.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        shell.add(buildHeader(), BorderLayout.NORTH);
        shell.add(buildCenter(), BorderLayout.CENTER);

        add(shell, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Lost Pet Finder");
        title.setForeground(INK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("A desktop rescue workflow for owners, volunteers, and community sightings.");
        subtitle.setForeground(new Color(94, 103, 125));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        statsLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        statsLabel.setForeground(ACCENT);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panel.add(textPanel, BorderLayout.WEST);
        panel.add(statsLabel, BorderLayout.EAST);
        return panel;
    }

    private JSplitPane buildCenter() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBorder(null);
        splitPane.setResizeWeight(0.58);
        splitPane.setLeftComponent(buildExplorerPanel());
        splitPane.setRightComponent(buildActionPanel());
        return splitPane;
    }

    private JPanel buildExplorerPanel() {
        JPanel panel = createCardPanel("Reports Explorer");
        panel.setLayout(new BorderLayout(12, 12));

        JPanel searchPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("City"));
        searchPanel.add(searchCityField);
        searchPanel.add(new JLabel("Species"));
        searchPanel.add(searchSpeciesField);

        JButton searchButton = createPrimaryButton("Search");
        searchButton.addActionListener(event -> refreshReports(service.searchReports(searchCityField.getText(), searchSpeciesField.getText())));

        JButton showAllButton = createSecondaryButton("Show All");
        showAllButton.addActionListener(event -> {
            searchCityField.setText("");
            searchSpeciesField.setText("");
            refreshReports(service.getAllReports());
        });

        JButton activeOnlyButton = createSecondaryButton("Active Only");
        activeOnlyButton.addActionListener(event -> refreshReports(service.getActiveReports()));

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchActions.setOpaque(false);
        searchActions.add(searchButton);
        searchActions.add(showAllButton);
        searchActions.add(activeOnlyButton);
        searchPanel.add(new JLabel());
        searchPanel.add(searchActions);
        searchPanel.add(new JLabel());
        searchPanel.add(new JLabel());

        reportTable.setRowHeight(28);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelectedReportDetails();
            }
        });

        JScrollPane tableScroll = new JScrollPane(reportTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(224, 229, 238)));

        JPanel detailPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        detailPanel.setOpaque(false);
        detailPanel.add(wrapArea("Report Details", reportDetailsArea));
        detailPanel.add(wrapArea("Community Sightings", sightingsArea));

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(detailPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(buildOwnerCard());
        panel.add(Box.createVerticalStrut(12));
        panel.add(buildReportCard());
        panel.add(Box.createVerticalStrut(12));
        panel.add(buildSightingCard());
        panel.add(Box.createVerticalStrut(12));
        panel.add(buildStatusCard());
        return panel;
    }

    private JPanel buildOwnerCard() {
        JPanel panel = createCardPanel("Register Owner");
        panel.setLayout(new BorderLayout(10, 10));
        panel.add(buildFormGrid(new String[]{"Name", "Phone", "Email", "City"},
                new java.awt.Component[]{ownerNameField, ownerPhoneField, ownerEmailField, ownerCityField}), BorderLayout.CENTER);

        JButton saveOwnerButton = createPrimaryButton("Save Owner");
        saveOwnerButton.addActionListener(event -> registerOwner());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(saveOwnerButton);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportCard() {
        JPanel panel = createCardPanel("Create Lost Pet Report");
        panel.setLayout(new BorderLayout(10, 10));

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);
        addField(form, "Owner", ownerDropdown);
        addField(form, "Pet Name", petNameField);
        addField(form, "Species", speciesField);
        addField(form, "Breed", breedField);
        addField(form, "Color", colorField);
        addField(form, "City", reportCityField);
        addField(form, "Last Seen Location", lastSeenLocationField);
        addField(form, "Last Seen Date", lastSeenDateField);
        addField(form, "Contact Phone", contactPhoneField);
        addField(form, "Image Path", imagePathField);
        addField(form, "Latitude", latitudeField);
        addField(form, "Longitude", longitudeField);
        addField(form, "Tags", tagsField);
        addField(form, "Description", new JScrollPane(descriptionArea));

        JButton createButton = createPrimaryButton("Publish Report");
        createButton.addActionListener(event -> createReport());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(createButton);

        panel.add(form, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSightingCard() {
        JPanel panel = createCardPanel("Add Sighting To Selected Report");
        panel.setLayout(new BorderLayout(10, 10));
        sightingNotesArea.setLineWrap(true);
        sightingNotesArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setOpaque(false);
        addField(form, "Reporter Name", sightingReporterField);
        addField(form, "Location", sightingLocationField);
        addField(form, "City", sightingCityField);
        addField(form, "Confidence 1-10", sightingConfidenceField);
        addField(form, "Notes", new JScrollPane(sightingNotesArea));

        JButton addButton = createSecondaryButton("Add Sighting");
        addButton.addActionListener(event -> addSighting());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(addButton);

        panel.add(form, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatusCard() {
        JPanel panel = createCardPanel("Report Actions");
        panel.setLayout(new BorderLayout(10, 10));

        JLabel info = new JLabel("Select a report from the table, then mark it as found when the pet is reunited.");
        info.setForeground(new Color(94, 103, 125));

        JButton markFoundButton = createSecondaryButton("Mark Selected Report As Found");
        markFoundButton.addActionListener(event -> markSelectedReportFound());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(markFoundButton);

        panel.add(info, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel wrapArea(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(new JLabel(title), BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(220, 170));
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFormGrid(String[] labels, java.awt.Component[] fields) {
        JPanel panel = new JPanel(new GridLayout(labels.length, 2, 10, 10));
        panel.setOpaque(false);
        for (int index = 0; index < labels.length; index++) {
            addField(panel, labels[index], fields[index]);
        }
        return panel;
    }

    private void addField(JPanel panel, String label, java.awt.Component field) {
        JLabel jLabel = new JLabel(label);
        jLabel.setForeground(INK);
        panel.add(jLabel);
        panel.add(field);
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 230, 239)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1000));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(INK);

        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);
        wrapper.add(titleLabel, BorderLayout.NORTH);
        panel.setLayout(new BorderLayout());
        panel.add(wrapper, BorderLayout.NORTH);
        return panel;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(234, 240, 249));
        button.setForeground(INK);
        button.setFocusPainted(false);
        return button;
    }

    private JTextArea createReadOnlyArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(Color.WHITE);
        return area;
    }

    private void registerOwner() {
        if (ownerNameField.getText().isBlank() || ownerPhoneField.getText().isBlank() || ownerCityField.getText().isBlank()) {
            showError("Name, phone, and city are required for owner registration.");
            return;
        }

        UserProfile user = service.registerOwner(
                ownerNameField.getText().trim(),
                ownerPhoneField.getText().trim(),
                ownerEmailField.getText().trim(),
                ownerCityField.getText().trim()
        );

        clearOwnerForm();
        refreshOwnerDropdown();
        showMessage("Owner registered: " + user.getName());
    }

    private void createReport() {
        OwnerOption owner = (OwnerOption) ownerDropdown.getSelectedItem();
        if (owner == null) {
            showError("Please register an owner first.");
            return;
        }

        if (petNameField.getText().isBlank() || speciesField.getText().isBlank() || reportCityField.getText().isBlank()) {
            showError("Pet name, species, and city are required.");
            return;
        }

        PetReport report = service.createLostPetReport(
                owner.id(),
                petNameField.getText().trim(),
                speciesField.getText().trim(),
                breedField.getText().trim(),
                colorField.getText().trim(),
                reportCityField.getText().trim(),
                lastSeenLocationField.getText().trim(),
                lastSeenDateField.getText().trim(),
                descriptionArea.getText().trim(),
                contactPhoneField.getText().trim(),
                imagePathField.getText().trim(),
                parseOptionalDouble(latitudeField.getText()),
                parseOptionalDouble(longitudeField.getText()),
                parseTags(tagsField.getText())
        );

        clearReportForm();
        refreshReports(service.getAllReports());
        selectReport(report.getId());
        showMessage("Lost pet report published for " + report.getPetName() + ".");
    }

    private void addSighting() {
        PetReport report = getSelectedReport();
        if (report == null) {
            showError("Select a report before adding a sighting.");
            return;
        }

        if (sightingReporterField.getText().isBlank() || sightingLocationField.getText().isBlank()) {
            showError("Reporter name and location are required.");
            return;
        }

        int confidence;
        try {
            confidence = Integer.parseInt(sightingConfidenceField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Confidence must be a number between 1 and 10.");
            return;
        }

        if (confidence < 1 || confidence > 10) {
            showError("Confidence must be between 1 and 10.");
            return;
        }

        service.addSighting(
                report.getId(),
                sightingReporterField.getText().trim(),
                sightingLocationField.getText().trim(),
                sightingCityField.getText().trim(),
                LocalDateTime.now().format(SIGHTING_FORMAT),
                sightingNotesArea.getText().trim(),
                confidence
        );

        clearSightingForm();
        refreshReports(service.getAllReports());
        selectReport(report.getId());
        showMessage("Sighting added to " + report.getPetName() + ".");
    }

    private void markSelectedReportFound() {
        PetReport report = getSelectedReport();
        if (report == null) {
            showError("Select a report first.");
            return;
        }

        if (report.getStatus() == PetStatus.FOUND) {
            showError("This report is already marked as found.");
            return;
        }

        service.markPetFound(report.getId());
        refreshReports(service.getAllReports());
        selectReport(report.getId());
        showMessage(report.getPetName() + " was marked as found.");
    }

    private void refreshOwnerDropdown() {
        DefaultComboBoxModel<OwnerOption> model = new DefaultComboBoxModel<>();
        for (UserProfile user : service.getUsers()) {
            model.addElement(new OwnerOption(user.getId(), user.getName(), user.getCity()));
        }
        ownerDropdown.setModel(model);
    }

    private void refreshReports(List<PetReport> reports) {
        visibleReports = new ArrayList<>(reports);
        reportTableModel.setRowCount(0);

        for (PetReport report : visibleReports) {
            reportTableModel.addRow(new Object[]{
                    report.getPetName(),
                    report.getSpecies(),
                    report.getCity(),
                    report.getLastSeenDate(),
                    report.getStatus().name(),
                    report.getId()
            });
        }

        updateStats();
        if (!visibleReports.isEmpty()) {
            reportTable.setRowSelectionInterval(0, 0);
            updateSelectedReportDetails();
        } else {
            reportDetailsArea.setText("No reports to display.");
            sightingsArea.setText("No sightings to display.");
        }
    }

    private void updateSelectedReportDetails() {
        PetReport report = getSelectedReport();
        if (report == null) {
            reportDetailsArea.setText("Select a report to view details.");
            sightingsArea.setText("No sightings to display.");
            return;
        }

        UserProfile owner = service.findUserById(report.getOwnerId());
        String ownerLine = owner == null ? "Unknown owner" : owner.getName() + " | " + owner.getPhone();

        StringBuilder details = new StringBuilder();
        details.append("Pet Name: ").append(report.getPetName()).append("\n");
        details.append("Species: ").append(report.getSpecies()).append("\n");
        details.append("Breed: ").append(report.getBreed()).append("\n");
        details.append("Color: ").append(report.getColor()).append("\n");
        details.append("City: ").append(report.getCity()).append("\n");
        details.append("Last Seen: ").append(report.getLastSeenLocation()).append(" on ").append(report.getLastSeenDate()).append("\n");
        details.append("Owner: ").append(ownerLine).append("\n");
        details.append("Contact: ").append(report.getContactPhone()).append("\n");
        details.append("Status: ").append(report.getStatus().name()).append("\n");
        details.append("Tags: ").append(String.join(", ", report.getTags())).append("\n");
        if (report.getLatitude() != null && report.getLongitude() != null) {
            details.append("Coordinates: ").append(report.getLatitude()).append(", ").append(report.getLongitude()).append("\n");
        }
        if (!report.getImagePath().isBlank()) {
            details.append("Image Path: ").append(report.getImagePath()).append("\n");
        }
        details.append("\nDescription\n").append(report.getDescription());
        reportDetailsArea.setText(details.toString());

        List<Sighting> sightings = service.getSightingsForReport(report.getId());
        if (sightings.isEmpty()) {
            sightingsArea.setText("No sightings yet for this report.");
            return;
        }

        StringBuilder sightingText = new StringBuilder();
        for (Sighting sighting : sightings) {
            sightingText.append(sighting.getReporterName()).append(" spotted this pet\n");
            sightingText.append("When: ").append(sighting.getSeenAt()).append("\n");
            sightingText.append("Where: ").append(sighting.getLocation()).append(", ").append(sighting.getCity()).append("\n");
            sightingText.append("Confidence: ").append(sighting.getConfidenceLevel()).append("/10\n");
            sightingText.append("Notes: ").append(sighting.getNotes()).append("\n\n");
        }
        sightingsArea.setText(sightingText.toString().trim());
    }

    private void updateStats() {
        long active = service.getActiveReports().size();
        long found = service.getAllReports().stream().filter(report -> report.getStatus() == PetStatus.FOUND).count();
        statsLabel.setText("Active reports: " + active + "    Reunited pets: " + found);
    }

    private PetReport getSelectedReport() {
        int row = reportTable.getSelectedRow();
        if (row < 0 || row >= visibleReports.size()) {
            return null;
        }
        return visibleReports.get(row);
    }

    private void selectReport(String reportId) {
        for (int index = 0; index < visibleReports.size(); index++) {
            if (visibleReports.get(index).getId().equals(reportId)) {
                reportTable.setRowSelectionInterval(index, index);
                updateSelectedReportDetails();
                return;
            }
        }
    }

    private Double parseOptionalDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Double.parseDouble(value.trim());
    }

    private List<String> parseTags(String rawTags) {
        List<String> tags = new ArrayList<>();
        for (String tag : rawTags.split(",")) {
            String normalized = tag.trim();
            if (!normalized.isBlank()) {
                tags.add(normalized);
            }
        }
        return tags;
    }

    private void clearOwnerForm() {
        ownerNameField.setText("");
        ownerPhoneField.setText("");
        ownerEmailField.setText("");
        ownerCityField.setText("");
    }

    private void clearReportForm() {
        petNameField.setText("");
        speciesField.setText("");
        breedField.setText("");
        colorField.setText("");
        reportCityField.setText("");
        lastSeenLocationField.setText("");
        lastSeenDateField.setText(LocalDate.now().toString());
        contactPhoneField.setText("");
        imagePathField.setText("");
        latitudeField.setText("");
        longitudeField.setText("");
        tagsField.setText("");
        descriptionArea.setText("");
    }

    private void clearSightingForm() {
        sightingReporterField.setText("");
        sightingLocationField.setText("");
        sightingCityField.setText("");
        sightingConfidenceField.setText("7");
        sightingNotesArea.setText("");
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Lost Pet Finder", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lost Pet Finder", JOptionPane.ERROR_MESSAGE);
    }

    private record OwnerOption(String id, String name, String city) {
        @Override
        public String toString() {
            return name + " - " + city;
        }
    }
}
