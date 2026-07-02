import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Advanced Swing GUI for the movie recommendation system.
 * Lets the user pick a profile, rate movies, and generate
 * content-based, collaborative, or hybrid recommendations.
 */
public class RecommenderGUI extends JFrame {

    private final RecommendationEngine engine = new RecommendationEngine();
    private User currentUser;

    // Theme
    private final Color BG = new Color(18, 18, 26);
    private final Color CARD = new Color(28, 28, 40);
    private final Color ACCENT = new Color(255, 87, 51);
    private final Color ACCENT_DARK = new Color(216, 67, 33);
    private final Color GOLD = new Color(255, 193, 7);
    private final Color TEXT_LIGHT = new Color(235, 235, 240);
    private final Color TEXT_MUTED = new Color(150, 150, 165);

    private JComboBox<String> userSelector;
    private DefaultTableModel ratingsModel;
    private JTable ratingsTable;
    private JPanel resultsPanel;
    private JLabel resultsHeader;
    private JComboBox<String> methodSelector;

    public RecommenderGUI() {
        setTitle("CineMatch - Movie Recommendation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        seedData();

        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildLeftPanel(), buildRightPanel());
        splitPane.setDividerLocation(420);
        splitPane.setBorder(null);
        splitPane.setBackground(BG);
        splitPane.setDividerSize(4);
        add(splitPane, BorderLayout.CENTER);

        loadUser((String) userSelector.getSelectedItem());
    }

    // ============================================================
    // DEMO DATA
    // ============================================================
    private void seedData() {
        engine.addMovie(new Movie(1, "The Galactic War", 2019, "Sci-Fi", "Action"));
        engine.addMovie(new Movie(2, "Love in Paris", 2018, "Romance", "Drama"));
        engine.addMovie(new Movie(3, "Mystery Manor", 2020, "Mystery", "Thriller"));
        engine.addMovie(new Movie(4, "Laugh Out Loud", 2017, "Comedy"));
        engine.addMovie(new Movie(5, "Deep Space Odyssey", 2021, "Sci-Fi", "Drama"));
        engine.addMovie(new Movie(6, "The Last Heist", 2016, "Action", "Thriller"));
        engine.addMovie(new Movie(7, "Hearts Entwined", 2022, "Romance", "Comedy"));
        engine.addMovie(new Movie(8, "Shadow Protocol", 2015, "Action", "Sci-Fi"));
        engine.addMovie(new Movie(9, "The Haunting Hour", 2019, "Horror", "Thriller"));
        engine.addMovie(new Movie(10, "Wedding Bells", 2020, "Romance", "Comedy"));
        engine.addMovie(new Movie(11, "Detective Crow", 2018, "Mystery", "Drama"));
        engine.addMovie(new Movie(12, "Comet Run", 2023, "Sci-Fi", "Action"));

        User alice = new User("Alice");
        alice.rate(1, 5); alice.rate(5, 4.5); alice.rate(8, 5); alice.rate(2, 2);
        User bob = new User("Bob");
        bob.rate(2, 5); bob.rate(7, 4.5); bob.rate(10, 5); bob.rate(1, 2);
        User carol = new User("Carol");
        carol.rate(3, 5); carol.rate(9, 4.5); carol.rate(11, 4); carol.rate(4, 3);
        User dave = new User("Dave");
        dave.rate(1, 4.5); dave.rate(6, 5); dave.rate(8, 4.5); dave.rate(12, 5);
        User guest = new User("Guest");

        engine.addUser(alice);
        engine.addUser(bob);
        engine.addUser(carol);
        engine.addUser(dave);
        engine.addUser(guest);
    }

    // ============================================================
    // HEADER
    // ============================================================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CARD);
        header.setPreferredSize(new Dimension(100, 80));
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 2, 0, ACCENT),
                new EmptyBorder(14, 24, 14, 24)));

        JLabel title = new JLabel("\uD83C\uDFAC CineMatch");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ACCENT);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JLabel userLbl = new JLabel("Profile:");
        userLbl.setForeground(TEXT_MUTED);
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        String[] names = engine.getAllUsers().stream().map(User::getName).toArray(String[]::new);
        userSelector = new JComboBox<>(names);
        userSelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userSelector.addActionListener(e -> loadUser((String) userSelector.getSelectedItem()));

        right.add(userLbl);
        right.add(userSelector);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ============================================================
    // LEFT PANEL: Rate movies
    // ============================================================
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 12));

        JLabel header = new JLabel("Rate Movies");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(TEXT_LIGHT);

        JLabel sub = new JLabel("Double-click a rating cell to set your score (1-5).");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);

        ratingsModel = new DefaultTableModel(new Object[]{"Movie", "Genres", "Your Rating"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 2;
            }
        };
        ratingsTable = new JTable(ratingsModel);
        ratingsTable.setRowHeight(30);
        ratingsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        ratingsTable.setBackground(CARD);
        ratingsTable.setForeground(TEXT_LIGHT);
        ratingsTable.setGridColor(new Color(50, 50, 65));
        ratingsTable.setSelectionBackground(ACCENT_DARK);
        ratingsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        ratingsTable.getTableHeader().setBackground(new Color(40, 40, 55));
        ratingsTable.getTableHeader().setForeground(TEXT_LIGHT);

        JComboBox<String> ratingOptions = new JComboBox<>(new String[]{"-", "1", "2", "3", "4", "5"});
        ratingsTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(ratingOptions));

        ratingsModel.addTableModelListener(e -> {
            if (e.getColumn() == 2 && currentUser != null) {
                int row = e.getFirstRow();
                applyRatingFromTable(row);
            }
        });

        JScrollPane scroll = new JScrollPane(ratingsTable);
        scroll.setBorder(new LineBorder(new Color(50, 50, 65), 1));
        scroll.getViewport().setBackground(CARD);

        JButton recommendBtn = new JButton("Get Recommendations \u2192");
        recommendBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        recommendBtn.setForeground(Color.WHITE);
        recommendBtn.setBackground(ACCENT);
        recommendBtn.setFocusPainted(false);
        recommendBtn.setBorder(new EmptyBorder(12, 16, 12, 16));
        recommendBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        recommendBtn.addActionListener(e -> generateRecommendations());

        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        methodPanel.setOpaque(false);
        JLabel methodLbl = new JLabel("Method:");
        methodLbl.setForeground(TEXT_MUTED);
        methodLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        methodSelector = new JComboBox<>(new String[]{
                "Hybrid (recommended)", "Content-Based (genres)", "Collaborative (similar users)"
        });
        methodSelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        methodPanel.add(methodLbl);
        methodPanel.add(methodSelector);

        JPanel topText = new JPanel();
        topText.setLayout(new BoxLayout(topText, BoxLayout.Y_AXIS));
        topText.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        topText.add(header);
        topText.add(sub);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(methodPanel, BorderLayout.NORTH);
        bottom.add(recommendBtn, BorderLayout.SOUTH);

        panel.add(topText, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void applyRatingFromTable(int row) {
        Object valueObj = ratingsModel.getValueAt(row, 2);
        String value = valueObj == null ? "-" : valueObj.toString();
        int movieId = movieIdForRow(row);

        if (value.equals("-")) {
            currentUser.removeRating(movieId);
        } else {
            try {
                double rating = Double.parseDouble(value);
                currentUser.rate(movieId, rating);
            } catch (NumberFormatException ignored) { }
        }
    }

    private int movieIdForRow(int row) {
        // Movie titles in the table are unique enough to map back via engine catalog order.
        String title = (String) ratingsModel.getValueAt(row, 0);
        for (Movie m : engine.getAllMovies()) {
            if (m.getTitle().equals(title)) return m.getId();
        }
        return -1;
    }

    // ============================================================
    // RIGHT PANEL: Recommendation results
    // ============================================================
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(20, 12, 20, 20));

        resultsHeader = new JLabel("Recommendations");
        resultsHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        resultsHeader.setForeground(TEXT_LIGHT);

        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(resultsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        JLabel placeholder = new JLabel("Rate a few movies (4-5 stars for ones you love), "
                + "then click \"Get Recommendations\".");
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        placeholder.setForeground(TEXT_MUTED);
        placeholder.setBorder(new EmptyBorder(10, 4, 10, 4));
        resultsPanel.add(placeholder);

        panel.add(resultsHeader, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ============================================================
    // CORE ACTIONS
    // ============================================================
    private void loadUser(String name) {
        currentUser = engine.getUser(name);
        ratingsModel.setRowCount(0);
        for (Movie m : engine.getAllMovies()) {
            Double rating = currentUser.getRating(m.getId());
            String ratingStr = rating == null ? "-" : String.valueOf(rating.intValue());
            ratingsModel.addRow(new Object[]{
                    m.getTitle(), String.join(", ", m.getGenres()), ratingStr
            });
        }
        resultsPanel.removeAll();
        JLabel placeholder = new JLabel("Rate a few movies, then click \"Get Recommendations\".");
        placeholder.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        placeholder.setForeground(TEXT_MUTED);
        resultsPanel.add(placeholder);
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private void generateRecommendations() {
        if (currentUser.getRatings().isEmpty()) {
            showEmptyState("Rate at least one movie first so I have something to learn from.");
            return;
        }

        String method = (String) methodSelector.getSelectedItem();
        List<RecommendationEngine.Recommendation> recs;

        if (method.startsWith("Content")) {
            recs = engine.contentBasedRecommendations(currentUser, 6);
        } else if (method.startsWith("Collaborative")) {
            recs = engine.collaborativeRecommendations(currentUser, 6);
        } else {
            recs = engine.hybridRecommendations(currentUser, 6);
        }

        resultsPanel.removeAll();

        if (recs.isEmpty()) {
            showEmptyState("No recommendations yet — try rating a wider variety of movies, "
                    + "or switch methods (collaborative filtering needs overlap with other users' ratings).");
            return;
        }

        for (RecommendationEngine.Recommendation rec : recs) {
            resultsPanel.add(buildRecommendationCard(rec));
            resultsPanel.add(Box.createVerticalStrut(10));
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private void showEmptyState(String message) {
        resultsPanel.removeAll();
        JLabel lbl = new JLabel("<html><body style='width:280px'>" + message + "</body></html>");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_MUTED);
        resultsPanel.add(lbl);
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    private JPanel buildRecommendationCard(RecommendationEngine.Recommendation rec) {
        JPanel card = new JPanel(new BorderLayout(12, 4));
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(50, 50, 65), 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        card.setMaximumSize(new Dimension(5000, 100));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textBox = new JPanel();
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        textBox.setOpaque(false);

        JLabel titleLbl = new JLabel(rec.movie.getTitle());
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(TEXT_LIGHT);

        JLabel genreLbl = new JLabel(rec.movie.getYear() + " \u2022 " + String.join(", ", rec.movie.getGenres()));
        genreLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        genreLbl.setForeground(TEXT_MUTED);

        JLabel reasonLbl = new JLabel(rec.reason);
        reasonLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        reasonLbl.setForeground(new Color(120, 170, 230));

        textBox.add(titleLbl);
        textBox.add(genreLbl);
        textBox.add(Box.createVerticalStrut(2));
        textBox.add(reasonLbl);

        JLabel scoreLbl = new JLabel(formatScore(rec));
        scoreLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        scoreLbl.setForeground(GOLD);
        scoreLbl.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(textBox, BorderLayout.CENTER);
        card.add(scoreLbl, BorderLayout.EAST);

        return card;
    }

    private String formatScore(RecommendationEngine.Recommendation rec) {
        if (rec.reason.startsWith("Users with similar")) {
            return String.format("%.1f \u2605", rec.score); // predicted rating out of 5
        }
        return String.format("%.0f%% match", rec.score * 100);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            RecommenderGUI app = new RecommenderGUI();
            app.setVisible(true);
        });
    }
}