package com.streaming.gui;

import com.streaming.algorithms.SearchHistory;
import com.streaming.engine.RecommendationEngine;
import com.streaming.engine.SearchEngine;
import com.streaming.model.SubscriptionPlan;
import com.streaming.model.UserPreferences;
import com.streaming.validator.RegexValidator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

/**
 * MainGUI - Full Java Swing GUI for Streaming Subscription Analysis.
 *
 * Dark theme with green accent (#76B900).
 * Features: Search, Autocomplete, Recommendations, Statistics, All Plans.
 *
 * Design Pattern: Facade - GUI only interacts with SearchEngine.
 *
 * @author All Group 14 members (collaborative)
 */
public class MainGUI extends JFrame {

    // ─── Colors ───────────────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(30, 30, 30);
    private static final Color BG_PANEL     = new Color(45, 45, 45);
    private static final Color BG_TABLE     = new Color(38, 38, 38);
    private static final Color GREEN_ACCENT = new Color(118, 185, 0);
    private static final Color TEXT_WHITE   = new Color(240, 240, 240);
    private static final Color TEXT_GRAY    = new Color(170, 170, 170);
    private static final Color HEADER_COLOR = new Color(118, 185, 0);

    // ─── Engine ───────────────────────────────────────────────────────────────
    private SearchEngine       searchEngine;
    private RecommendationEngine recEngine;

    // ─── UI Components ────────────────────────────────────────────────────────
    private JTextField     searchField;
    private JTable         resultsTable;
    private DefaultTableModel tableModel;
    private JTextArea      statsArea;
    private JPopupMenu     autocompletePopup;
    private JTabbedPane    tabbedPane;

    // Recommendation inputs
    private JTextField priceField;
    private JTextField streamsField;
    private JCheckBox  offlineCheck;
    private JCheckBox  adFreeCheck;
    private JComboBox<String> qualityCombo;

    public MainGUI() {
        searchEngine = new SearchEngine();
        recEngine    = new RecommendationEngine(searchEngine.getAllPlans());

        initFrame();
        initComponents();
        setVisible(true);
    }

    // ─── Frame Setup ──────────────────────────────────────────────────────────

    private void initFrame() {
        setTitle("Streaming Subscription Analysis");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setBackground(BG_DARK);
        getContentPane().setBackground(BG_DARK);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header
        add(createHeader(), BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG_DARK);
        tabbedPane.setForeground(TEXT_WHITE);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        tabbedPane.addTab("Search",          createSearchPanel());
        tabbedPane.addTab("Recommendations", createRecommendationsPanel());
        tabbedPane.addTab("Statistics",      createStatisticsPanel());
        tabbedPane.addTab("All Plans",       createAllPlansPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ─── Header ───────────────────────────────────────────────────────────────

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_DARK);
        header.setBorder(new EmptyBorder(15, 20, 10, 20));

        JLabel title = new JLabel("STREAMING ANALYSIS");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(GREEN_ACCENT);

        JLabel subtitle = new JLabel("Powered by Advanced Algorithms");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setForeground(TEXT_GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(BG_DARK);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JButton contactBtn = createGreenButton("CONTACT US");
        contactBtn.addActionListener(e -> showContactDialog());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(contactBtn, BorderLayout.EAST);
        return header;
    }

    // ─── Search Tab ───────────────────────────────────────────────────────────

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Search bar area
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setBackground(BG_DARK);

        JLabel searchLabel = new JLabel("SEARCH STREAMING PLANS");
        searchLabel.setForeground(TEXT_WHITE);
        searchLabel.setFont(new Font("Arial", Font.BOLD, 13));

        searchField = new JTextField();
        styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(0, 38));

        // Autocomplete popup
        autocompletePopup = new JPopupMenu();
        autocompletePopup.setBackground(BG_PANEL);
        autocompletePopup.setBorder(BorderFactory.createLineBorder(GREEN_ACCENT));

        // Real-time autocomplete
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { showAutocomplete(); }
            public void removeUpdate(DocumentEvent e)  { showAutocomplete(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JButton searchBtn = createGreenButton("SEARCH");
        searchBtn.addActionListener(e -> performSearch());

        JButton clearBtn = createGrayButton("CLEAR");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            clearTable();
            autocompletePopup.setVisible(false);
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnPanel.setBackground(BG_DARK);
        btnPanel.add(searchBtn);
        btnPanel.add(clearBtn);

        searchBar.add(searchLabel, BorderLayout.NORTH);
        JPanel inputRow = new JPanel(new BorderLayout(5, 0));
        inputRow.setBackground(BG_DARK);
        inputRow.add(searchField, BorderLayout.CENTER);
        inputRow.add(btnPanel, BorderLayout.EAST);
        searchBar.add(inputRow, BorderLayout.CENTER);

        // Results table
        String[] columns = {"Service", "Plan", "Price", "Streams", "Quality", "Offline", "Ads", "Score"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resultsTable = new JTable(tableModel);
        styleTable(resultsTable);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.setBackground(BG_TABLE);
        scrollPane.getViewport().setBackground(BG_TABLE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));

        // Enter key triggers search
        searchField.addActionListener(e -> performSearch());

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // ─── Recommendations Tab ─────────────────────────────────────────────────

    private JPanel createRecommendationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Input form
        JPanel form = new JPanel(new GridLayout(6, 2, 10, 8));
        form.setBackground(BG_DARK);

        form.add(makeLabel("Max Price ($):"));
        priceField = new JTextField("30.00");
        styleTextField(priceField);
        form.add(priceField);

        form.add(makeLabel("Min Streams:"));
        streamsField = new JTextField("2");
        styleTextField(streamsField);
        form.add(streamsField);

        form.add(makeLabel("Need Offline:"));
        offlineCheck = new JCheckBox();
        offlineCheck.setBackground(BG_DARK);
        form.add(offlineCheck);

        form.add(makeLabel("Prefer Ad-Free:"));
        adFreeCheck = new JCheckBox();
        adFreeCheck.setBackground(BG_DARK);
        form.add(adFreeCheck);

        form.add(makeLabel("Quality:"));
        String[] qualities = {"Any", "4K", "1080p", "720p"};
        qualityCombo = new JComboBox<>(qualities);
        qualityCombo.setBackground(BG_PANEL);
        qualityCombo.setForeground(TEXT_WHITE);
        form.add(qualityCombo);

        JButton recBtn = createGreenButton("GET RECOMMENDATIONS");
        recBtn.addActionListener(e -> showRecommendations());
        form.add(new JLabel(""));
        form.add(recBtn);

        // Results area
        JTextArea recArea = new JTextArea();
        recArea.setEditable(false);
        recArea.setBackground(BG_TABLE);
        recArea.setForeground(TEXT_WHITE);
        recArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        recArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        recArea.setName("recArea");

        JScrollPane scroll = new JScrollPane(recArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        // Store reference
        panel.putClientProperty("recArea", recArea);
        return panel;
    }

    // ─── Statistics Tab ───────────────────────────────────────────────────────

    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setBackground(BG_TABLE);
        statsArea.setForeground(GREEN_ACCENT);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statsArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        statsArea.setText(searchEngine.getStatistics());

        JScrollPane scroll = new JScrollPane(statsArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));

        JButton refreshBtn = createGreenButton("REFRESH");
        refreshBtn.addActionListener(e -> statsArea.setText(searchEngine.getStatistics()));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(BG_DARK);
        btnPanel.add(refreshBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ─── All Plans Tab ────────────────────────────────────────────────────────

    private JPanel createAllPlansPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        String[] cols = {"Service", "Plan", "Price", "Streams", "Quality", "Offline", "Ads"};
        DefaultTableModel allModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (SubscriptionPlan p : searchEngine.getAllPlans()) {
            allModel.addRow(new Object[]{
                    p.getService(), p.getPlanName(),
                    String.format("$%.2f", p.getPrice()),
                    p.getStreams(), p.getQuality(),
                    p.isOfflineDownload() ? "Yes" : "No",
                    p.isHasAds() ? "Yes" : "No"
            });
        }

        JTable allTable = new JTable(allModel);
        styleTable(allTable);

        JScrollPane scroll = new JScrollPane(allTable);
        scroll.getViewport().setBackground(BG_TABLE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80)));

        JLabel countLabel = new JLabel("Total Plans: " + searchEngine.getAllPlans().size());
        countLabel.setForeground(GREEN_ACCENT);
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        countLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(countLabel, BorderLayout.SOUTH);
        return panel;
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    private void performSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) return;

        autocompletePopup.setVisible(false);

        // Check spelling
        String corrected = searchEngine.checkAndCorrect(query);
        if (!corrected.equalsIgnoreCase(query)) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Did you mean: '" + corrected + "'?\nSearch for '" + corrected + "' instead?",
                    "Spell Checker", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                searchField.setText(corrected);
                query = corrected;
            }
        }

        List<SubscriptionPlan> results = searchEngine.search(query);
        populateTable(results);
    }

    private void showAutocomplete() {
        String text = searchField.getText().trim();
        if (text.length() < 1) {
            autocompletePopup.setVisible(false);
            return;
        }

        List<String> suggestions = searchEngine.getAutoCompleteSuggestions(text);
        autocompletePopup.removeAll();

        if (suggestions.isEmpty()) {
            autocompletePopup.setVisible(false);
            return;
        }

        for (String s : suggestions) {
            JMenuItem item = new JMenuItem(s);
            item.setBackground(BG_PANEL);
            item.setForeground(TEXT_WHITE);
            item.addActionListener(e -> {
                searchField.setText(s);
                autocompletePopup.setVisible(false);
            });
            autocompletePopup.add(item);
        }

        autocompletePopup.show(searchField, 0, searchField.getHeight());
    }

    private void showRecommendations() {
        try {
            double maxPrice    = Double.parseDouble(priceField.getText().trim());
            int    minStreams   = Integer.parseInt(streamsField.getText().trim());
            boolean offline    = offlineCheck.isSelected();
            boolean adFree     = adFreeCheck.isSelected();
            String quality     = qualityCombo.getSelectedItem().equals("Any") ? "" :
                                 (String) qualityCombo.getSelectedItem();

            UserPreferences prefs = new UserPreferences(maxPrice, minStreams, offline, adFree, quality);
            List<Map.Entry<SubscriptionPlan, Integer>> recs = recEngine.getRecommendations(prefs, 5);

            StringBuilder sb = new StringBuilder();
            sb.append("TOP RECOMMENDATIONS FOR YOU\n");
            sb.append("═".repeat(50)).append("\n\n");

            int rank = 1;
            for (Map.Entry<SubscriptionPlan, Integer> entry : recs) {
                sb.append("#").append(rank++).append(" - SCORE: ")
                  .append(entry.getValue()).append("/100\n");
                sb.append(recEngine.formatRecommendation(entry.getKey(), entry.getValue()));
                sb.append("─".repeat(40)).append("\n\n");
            }

            // Find recArea in recommendations tab
            Component recPanel = tabbedPane.getComponentAt(1);
            findAndSetText(recPanel, sb.toString());

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for price and streams.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showContactDialog() {
        JDialog dialog = new JDialog(this, "Contact Us", true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setBackground(BG_DARK);

        JPanel content = new JPanel(new GridLayout(0, 1, 5, 8));
        content.setBackground(BG_DARK);
        content.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Our Team", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(TEXT_WHITE);

        JTextField nameField  = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        styleTextField(nameField);
        styleTextField(emailField);
        styleTextField(phoneField);

        nameField.setText("Arbaaz");
        emailField.setText("arz@gmail.com");
        phoneField.setText("+12267873456");

        JButton submitBtn = createGreenButton("Submit");
        submitBtn.addActionListener(e -> {
            String emailErr = RegexValidator.getEmailError(emailField.getText());
            String phoneErr = RegexValidator.getPhoneError(phoneField.getText());

            if (!emailErr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, emailErr, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phoneErr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, phoneErr, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(dialog, "Sent Successfully!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        content.add(title);
        content.add(nameField);
        content.add(emailField);
        content.add(phoneField);
        content.add(submitBtn);

        dialog.add(content);
        dialog.setVisible(true);
    }

    // ─── Table Helpers ────────────────────────────────────────────────────────

    private void populateTable(List<SubscriptionPlan> plans) {
        tableModel.setRowCount(0);
        for (SubscriptionPlan p : plans) {
            tableModel.addRow(new Object[]{
                    p.getService(), p.getPlanName(),
                    String.format("$%.2f", p.getPrice()),
                    p.getStreams(), p.getQuality(),
                    p.isOfflineDownload() ? "Yes" : "No",
                    p.isHasAds() ? "Yes" : "No",
                    "10.0"
            });
        }
    }

    private void clearTable() {
        tableModel.setRowCount(0);
    }

    // ─── Style Helpers ────────────────────────────────────────────────────────

    private void styleTextField(JTextField field) {
        field.setBackground(BG_PANEL);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 80)),
                new EmptyBorder(5, 8, 5, 8)));
        field.setFont(new Font("Arial", Font.PLAIN, 13));
    }

    private void styleTable(JTable table) {
        table.setBackground(BG_TABLE);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(new Color(60, 60, 60));
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(70, 100, 30));
        table.setSelectionForeground(TEXT_WHITE);

        JTableHeader header = table.getTableHeader();
        header.setBackground(HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
    }

    private JButton createGreenButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(GREEN_ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createGrayButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(90, 90, 90));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setFocusPainted(false);
        return btn;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_WHITE);
        lbl.setFont(new Font("Arial", Font.PLAIN, 13));
        return lbl;
    }

    private void findAndSetText(Component comp, String text) {
        if (comp instanceof JScrollPane) {
            Component view = ((JScrollPane) comp).getViewport().getView();
            if (view instanceof JTextArea) {
                ((JTextArea) view).setText(text);
                return;
            }
        }
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                findAndSetText(child, text);
            }
        }
    }

    // ─── Main ─────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(MainGUI::new);
    }
}
