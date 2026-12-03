import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Fitness Tracker GUI — CSC 151 final project (Abdul Memon & Yusupha Faal).
 * An offline Java Swing desktop application (not a console program).
 * Run the main method in IntelliJ IDEA, or use java FitnessTrackerGUI.
 */
public class FitnessTrackerGUI extends JFrame {
    private static final Color BG = new Color(12, 22, 33);
    private static final Color SIDEBAR = new Color(17, 30, 44);
    private static final Color PANEL = new Color(24, 41, 55);
    private static final Color PANEL2 = new Color(34, 55, 70);
    private static final Color TEXT = new Color(235, 247, 245);
    private static final Color MUTED = new Color(154, 179, 188);
    private static final Color GREEN = new Color(68, 226, 166);
    private static final Color RED = new Color(252, 126, 125);
    private static final Color BLUE = new Color(127, 185, 248);
    private static final Color GOLD = new Color(245, 196, 119);
    private static final Font UI = new Font("Segoe UI", Font.PLAIN, 14);

    private User user;
    private final ArrayList<DailyLog> logs = new ArrayList<>();
    private LocalDate selectedDate = LocalDate.now();
    private String page = "Dashboard";
    private JPanel mainContent;
    private JPanel nav;
    private JLabel dateLabel;
    private JLabel subtitle;

    public static void main(String[] args) {
        // Use the built-in Windows/OS font renderer; no external dependencies.
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default Swing look-and-feel still works.
            }
            try {
                FitnessTrackerGUI app = new FitnessTrackerGUI();
                app.setVisible(true);
            } catch (IOException error) {
                JOptionPane.showMessageDialog(null,
                        "Could not load saved tracker data: " + error.getMessage()
                                + "\nThe app will not overwrite that file. Back it up or fix it first.",
                        "Saved data error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    FitnessTrackerGUI() throws IOException {
        super("FitTrack | Fitness Tracker");
        DataManager.SavedData saved = DataManager.load();
        if (saved != null) {
            user = saved.user;
            logs.addAll(saved.logs);
        } else {
            user = new User("Fitness User", 2000, 150, 200, 65);
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 830);
        setMinimumSize(new Dimension(960, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        getContentPane().setLayout(new BorderLayout());
        makeFrame();
        showPage("Dashboard");
    }

    private void makeFrame() {
        JPanel left = new JPanel(new BorderLayout());
        left.setPreferredSize(new Dimension(225, 1));
        left.setBackground(SIDEBAR);
        left.setBorder(new EmptyBorder(27, 17, 21, 17));

        JPanel brand = transparentVertical();
        JLabel logo = label("FITTRACK", 26, Font.BOLD, GREEN);
        brand.add(logo);
        brand.add(Box.createVerticalStrut(5));
        brand.add(label("YOUR FITNESS, SIMPLIFIED", 10, Font.BOLD, MUTED));
        brand.add(Box.createVerticalStrut(43));
        left.add(brand, BorderLayout.NORTH);

        nav = transparentVertical();
        nav.setOpaque(false);
        left.add(nav, BorderLayout.CENTER);

        JPanel foot = transparentVertical();
        foot.add(label("CSC 151 • JAVA FINAL", 11, Font.BOLD, MUTED));
        foot.add(Box.createVerticalStrut(6));
        foot.add(label("Abdul Memon", 12, Font.PLAIN, TEXT));
        foot.add(label("Yusupha Faal", 12, Font.PLAIN, TEXT));
        left.add(foot, BorderLayout.SOUTH);
        getContentPane().add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 31, 16, 31));
        JPanel titleArea = transparentVertical();
        titleArea.add(label("YOUR DAILY FITNESS SPACE", 11, Font.BOLD, GREEN));
        titleArea.add(Box.createVerticalStrut(6));
        subtitle = label("Simple tracking. Real progress.", 18, Font.PLAIN, MUTED);
        titleArea.add(subtitle);
        header.add(titleArea, BorderLayout.WEST);

        JPanel dateControl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 4));
        dateControl.setOpaque(false);
        PillButton prev = new PillButton("‹", PANEL2, TEXT);
        prev.setPreferredSize(new Dimension(43, 39));
        prev.addActionListener(e -> changeDate(selectedDate.minusDays(1)));
        dateControl.add(prev);
        dateLabel = label("", 14, Font.BOLD, TEXT);
        dateLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dateLabel.setToolTipText("Click to choose a date (YYYY-MM-DD)");
        dateLabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                String entered = JOptionPane.showInputDialog(FitnessTrackerGUI.this,
                        "Enter date (YYYY-MM-DD):", selectedDate.toString());
                if (entered == null) return;
                try { changeDate(LocalDate.parse(entered.trim())); }
                catch (DateTimeParseException ex) { showError("Enter a valid date such as 2026-11-27."); }
            }
        });
        dateControl.add(dateLabel);
        PillButton next = new PillButton("›", PANEL2, TEXT);
        next.setPreferredSize(new Dimension(43, 39));
        next.addActionListener(e -> changeDate(selectedDate.plusDays(1)));
        dateControl.add(next);
        header.add(dateControl, BorderLayout.EAST);
        right.add(header, BorderLayout.NORTH);

        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BG);
        right.add(mainContent, BorderLayout.CENTER);
        getContentPane().add(right, BorderLayout.CENTER);
    }

    private void changeDate(LocalDate date) {
        selectedDate = date;
        showPage(page);
    }

    private void showPage(String name) {
        page = name;
        dateLabel.setText(selectedDate.toString());
        subtitle.setText(name.equals("Dashboard") ? "Welcome back. Your goals are one check-in away."
                : name.equals("Goals") ? "Make your targets work for you." : "Small steps add up over time.");
        updateNavigation();
        JPanel content;
        switch (name) {
            case "Food Diary": content = foodPage(); break;
            case "Workouts": content = workoutsPage(); break;
            case "Progress": content = historyPage(); break;
            case "Goals": content = goalsPage(); break;
            default: content = dashboardPage();
        }
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        mainContent.removeAll();
        mainContent.add(scroll, BorderLayout.CENTER);
        mainContent.revalidate();
        mainContent.repaint();
    }

    private void updateNavigation() {
        nav.removeAll();
        nav.add(label("MENU", 10, Font.BOLD, MUTED));
        nav.add(Box.createVerticalStrut(13));
        String[] pages = {"Dashboard", "Food Diary", "Workouts", "Progress", "Goals"};
        String[] icons = {"◉", "☷", "◆", "▥", "⚙"};
        for (int i = 0; i < pages.length; i++) {
            final String target = pages[i];
            PillButton b = new PillButton(icons[i] + "   " + target,
                    page.equals(target) ? new Color(33, 75, 74) : SIDEBAR,
                    page.equals(target) ? GREEN : MUTED);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 47));
            b.setPreferredSize(new Dimension(180, 47));
            b.addActionListener(e -> showPage(target));
            nav.add(b);
            nav.add(Box.createVerticalStrut(8));
        }
        nav.revalidate();
        nav.repaint();
    }

    private JPanel pageBase(String heading, String supporting) {
        JPanel root = transparentVertical();
        root.setBackground(BG);
        root.setOpaque(true);
        root.setBorder(new EmptyBorder(13, 30, 38, 30));
        root.add(label(heading, 30, Font.BOLD, TEXT));
        root.add(Box.createVerticalStrut(6));
        root.add(label(supporting, 14, Font.PLAIN, MUTED));
        root.add(Box.createVerticalStrut(24));
        return root;
    }

    private JPanel dashboardPage() {
        DailyLog log = findDay(selectedDate);
        if (log == null) log = new DailyLog(selectedDate);
        JPanel root = pageBase("Daily dashboard", "Your nutrition and activity, without the clutter.");

        JPanel metrics = new JPanel(new GridLayout(1, 3, 15, 0));
        metrics.setOpaque(false);
        metrics.add(metricCard("CALORIES EATEN", format(log.getTotalCalories()), "kcal today", GREEN));
        int remaining = user.getCalorieGoal() - log.getTotalCalories();
        metrics.add(metricCard("CALORIE GOAL", format(user.getCalorieGoal()), "kcal daily target", BLUE));
        metrics.add(metricCard("WORKOUT TIME", log.getTotalWorkoutMinutes() + " min",
                log.getWorkouts().size() + " workouts logged", GOLD));
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(metrics);
        root.add(Box.createVerticalStrut(18));

        RoundedPanel goals = new RoundedPanel(PANEL, 20);
        goals.setLayout(new BoxLayout(goals, BoxLayout.Y_AXIS));
        goals.setBorder(new EmptyBorder(23, 25, 25, 25));
        goals.add(label("NUTRITION PROGRESS", 13, Font.BOLD, GREEN));
        goals.add(Box.createVerticalStrut(14));
        goals.add(meterRow("Calories", log.getTotalCalories(), user.getCalorieGoal(), "kcal", GREEN));
        goals.add(Box.createVerticalStrut(15));
        goals.add(meterRow("Protein", log.getTotalProtein(), user.getProteinGoal(), "g", BLUE));
        goals.add(Box.createVerticalStrut(15));
        goals.add(meterRow("Carbs", log.getTotalCarbs(), user.getCarbGoal(), "g", GOLD));
        goals.add(Box.createVerticalStrut(15));
        goals.add(meterRow("Fats", log.getTotalFats(), user.getFatGoal(), "g", GREEN));
        goals.add(Box.createVerticalStrut(18));
        if (remaining < 0) {
            goals.add(label("▲  " + format(-remaining) + " kcal OVER your daily goal. Keep tracking normally.",
                    14, Font.BOLD, RED));
        } else if (remaining == 0) {
            goals.add(label("✓  Exactly on your calorie goal.", 14, Font.BOLD, GREEN));
        } else {
            goals.add(label("✓  " + format(remaining) + " kcal remaining today.", 14, Font.BOLD, MUTED));
        }
        goals.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(goals);
        root.add(Box.createVerticalStrut(18));

        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setOpaque(false);
        RoundedPanel foods = new RoundedPanel(PANEL, 20);
        foods.setLayout(new BoxLayout(foods, BoxLayout.Y_AXIS));
        foods.setBorder(new EmptyBorder(20, 22, 20, 22));
        foods.add(label("FOOD DIARY", 13, Font.BOLD, GREEN));
        foods.add(Box.createVerticalStrut(13));
        if (log.getFoods().isEmpty()) foods.add(label("No food logged yet. Add your first meal.", 13, Font.PLAIN, MUTED));
        else for (Food f : log.getFoods()) {
            foods.add(label(f.getMeal() + "  •  " + clip(f.getName(), 28), 13, Font.PLAIN, TEXT));
            foods.add(label("       " + f.getCalories() + " kcal  ·  " + format(f.getProtein()) + " g protein", 12, Font.PLAIN, MUTED));
            foods.add(Box.createVerticalStrut(9));
        }
        lower.add(foods);

        RoundedPanel activity = new RoundedPanel(PANEL, 20);
        activity.setLayout(new BoxLayout(activity, BoxLayout.Y_AXIS));
        activity.setBorder(new EmptyBorder(20, 22, 20, 22));
        activity.add(label("TODAY'S WORKOUTS", 13, Font.BOLD, GREEN));
        activity.add(Box.createVerticalStrut(13));
        if (log.getWorkouts().isEmpty()) activity.add(label("No workout logged yet.", 13, Font.PLAIN, MUTED));
        else for (Workout w : log.getWorkouts()) {
            activity.add(label(clip(w.getName(), 25), 14, Font.BOLD, TEXT));
            activity.add(label(w.getDescription(), 12, Font.PLAIN, MUTED));
            activity.add(Box.createVerticalStrut(11));
        }
        lower.add(activity);
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(lower);
        root.add(Box.createVerticalStrut(20));
        return root;
    }

    private JPanel metricCard(String heading, String value, String detail, Color accent) {
        RoundedPanel card = new RoundedPanel(PANEL, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(21, 22, 18, 22));
        card.add(label(heading, 11, Font.BOLD, MUTED));
        card.add(Box.createVerticalStrut(11));
        card.add(label(value, 30, Font.BOLD, accent));
        card.add(Box.createVerticalStrut(5));
        card.add(label(detail, 12, Font.PLAIN, MUTED));
        return card;
    }

    private JPanel meterRow(String title, double value, double goal, String unit, Color accent) {
        JPanel item = transparentVertical();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(label(title, 14, Font.BOLD, TEXT), BorderLayout.WEST);
        double percentage = goal > 0 ? value / goal * 100 : 0;
        String suffix = goal > 0 ? String.format("%.0f%%", percentage) : "no goal";
        JLabel amount = label(format(value) + " / " + format(goal) + " " + unit + "   ·   " + suffix,
                13, Font.BOLD, value > goal && goal > 0 ? RED : MUTED);
        top.add(amount, BorderLayout.EAST);
        item.add(top);
        item.add(Box.createVerticalStrut(8));
        item.add(new MeterBar(value, goal, accent));
        if (goal > 0 && value > goal) {
            item.add(Box.createVerticalStrut(6));
            item.add(label("Over by " + format(value - goal) + " " + unit, 11, Font.BOLD, RED));
        }
        return item;
    }

    private JPanel foodPage() {
        JPanel root = pageBase("Food diary", "Add meals manually, and see your macros update instantly.");
        JPanel columns = new JPanel(new BorderLayout(17, 0));
        columns.setOpaque(false);
        RoundedPanel entry = formCard("ADD FOOD");
        JTextField name = field();
        JComboBox<String> meal = combo("Breakfast", "Lunch", "Dinner", "Snack");
        JTextField cal = field(), p = field(), c = field(), f = field();
        addFormRow(entry, "Food name", name);
        addFormRow(entry, "Meal", meal);
        addFormRow(entry, "Calories (kcal)", cal);
        addFormRow(entry, "Protein (g)", p);
        addFormRow(entry, "Carbs (g)", c);
        addFormRow(entry, "Fat (g)", f);
        PillButton add = new PillButton("+  Add food to diary", GREEN, BG);
        add.addActionListener(e -> {
            try {
                String foodName = required(name.getText(), "Food name");
                int calories = parseInt(cal.getText(), "Calories", 0);
                double protein = parseDouble(p.getText(), "Protein", 0);
                double carbs = parseDouble(c.getText(), "Carbs", 0);
                double fat = parseDouble(f.getText(), "Fat", 0);
                getOrCreateDay(selectedDate).addFood(new Food(foodName, meal.getSelectedItem().toString(),
                        calories, protein, carbs, fat));
                save();
                showPage("Food Diary");
            } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
        });
        entry.add(add);
        entry.setPreferredSize(new Dimension(315, 510));
        columns.add(entry, BorderLayout.WEST);

        RoundedPanel diary = formCard("RECORDED FOOD / " + selectedDate);
        DailyLog log = findDay(selectedDate);
        String[] headings = {"Meal", "Food", "Kcal", "P (g)", "C (g)", "F (g)"};
        DefaultTableModel model = nonEditableTable(headings);
        if (log != null) for (Food food : log.getFoods()) model.addRow(new Object[]{food.getMeal(), food.getName(),
                food.getCalories(), format(food.getProtein()), format(food.getCarbs()), format(food.getFats())});
        JTable table = styledTable(model);
        diary.add(tablePane(table, 320));
        diary.add(Box.createVerticalStrut(15));
        PillButton del = new PillButton("Remove selected food", PANEL2, RED);
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a food row first."); return; }
            DailyLog day = findDay(selectedDate);
            if (day != null) {
                day.getFoods().remove(table.convertRowIndexToModel(row));
                save(); showPage("Food Diary");
            }
        });
        diary.add(del);
        diary.add(Box.createVerticalStrut(13));
        if (log != null) diary.add(label("Total: " + format(log.getTotalCalories()) + " kcal  |  "
                + format(log.getTotalProtein()) + " g protein", 14, Font.BOLD, GREEN));
        columns.add(diary, BorderLayout.CENTER);
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(columns);
        return root;
    }

    private JPanel workoutsPage() {
        JPanel root = pageBase("Workout tracker", "Record cardio or strength training with the details that matter.");
        JPanel columns = new JPanel(new BorderLayout(17, 0));
        columns.setOpaque(false);
        RoundedPanel entry = formCard("ADD WORKOUT");
        JComboBox<String> type = combo("Cardio", "Strength");
        JTextField name = field(), duration = field(), extra = field(), reps = field();
        JLabel extraLabel = label("Distance (km)", 12, Font.BOLD, MUTED);
        JLabel repsLabel = label("Reps per set", 12, Font.BOLD, MUTED);
        addFormRow(entry, "Workout type", type);
        addFormRow(entry, "Exercise name", name);
        addFormRow(entry, "Minutes", duration);
        entry.add(extraLabel);
        entry.add(Box.createVerticalStrut(5));
        entry.add(extra);
        entry.add(Box.createVerticalStrut(13));
        entry.add(repsLabel);
        entry.add(Box.createVerticalStrut(5));
        entry.add(reps);
        entry.add(Box.createVerticalStrut(19));
        Runnable updateType = () -> {
            boolean strength = "Strength".equals(type.getSelectedItem());
            extraLabel.setText(strength ? "Number of sets" : "Distance (km)");
            repsLabel.setVisible(strength);
            reps.setVisible(strength);
        };
        type.addActionListener(e -> updateType.run());
        updateType.run();
        PillButton add = new PillButton("+  Save workout", GREEN, BG);
        add.addActionListener(e -> {
            try {
                String exercise = required(name.getText(), "Exercise name");
                int minutes = parseInt(duration.getText(), "Minutes", 1);
                Workout workout;
                if ("Cardio".equals(type.getSelectedItem())) {
                    workout = new CardioWorkout(exercise, minutes, parseDouble(extra.getText(), "Distance", 0));
                } else {
                    workout = new StrengthWorkout(exercise, minutes,
                            parseInt(extra.getText(), "Sets", 1), parseInt(reps.getText(), "Reps", 1));
                }
                getOrCreateDay(selectedDate).addWorkout(workout);
                save(); showPage("Workouts");
            } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
        });
        entry.add(add);
        entry.setPreferredSize(new Dimension(315, 465));
        columns.add(entry, BorderLayout.WEST);

        RoundedPanel record = formCard("RECORDED WORKOUTS / " + selectedDate);
        DefaultTableModel model = nonEditableTable("Type", "Exercise", "Min", "Details");
        DailyLog log = findDay(selectedDate);
        if (log != null) for (Workout w : log.getWorkouts()) {
            String typ = w instanceof CardioWorkout ? "Cardio" : "Strength";
            String details = w instanceof CardioWorkout ?
                    format(((CardioWorkout) w).getDistanceKm()) + " km" :
                    ((StrengthWorkout) w).getSets() + " sets × " + ((StrengthWorkout) w).getReps() + " reps";
            model.addRow(new Object[]{typ, w.getName(), w.getDurationMinutes(), details});
        }
        JTable table = styledTable(model);
        record.add(tablePane(table, 300));
        record.add(Box.createVerticalStrut(15));
        PillButton del = new PillButton("Remove selected workout", PANEL2, RED);
        del.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a workout row first."); return; }
            DailyLog day = findDay(selectedDate);
            if (day != null) {
                day.getWorkouts().remove(table.convertRowIndexToModel(row));
                save(); showPage("Workouts");
            }
        });
        record.add(del);
        record.add(Box.createVerticalStrut(17));
        record.add(label("Total workout time: " + (log == null ? 0 : log.getTotalWorkoutMinutes())
                + " minutes", 17, Font.BOLD, GREEN));
        record.add(Box.createVerticalStrut(7));
        record.add(label("Workout calories are not subtracted from food intake.", 12, Font.PLAIN, MUTED));
        columns.add(record, BorderLayout.CENTER);
        columns.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(columns);
        return root;
    }

    private JPanel historyPage() {
        JPanel root = pageBase("Progress history", "Compare your nutrition and workouts across recorded days.");
        RoundedPanel history = formCard("YOUR TRACKING HISTORY");
        DefaultTableModel model = nonEditableTable("Date", "Calories", "% of goal", "Protein (g)",
                "Carbs (g)", "Fat (g)", "Workouts (min)");
        ArrayList<DailyLog> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.comparing(DailyLog::getDate).reversed());
        for (DailyLog day : sorted) {
            model.addRow(new Object[]{day.getDate().toString(), day.getTotalCalories(),
                    String.format("%.1f%%", (100.0 * day.getTotalCalories() / user.getCalorieGoal())),
                    format(day.getTotalProtein()), format(day.getTotalCarbs()),
                    format(day.getTotalFats()), day.getTotalWorkoutMinutes()});
        }
        JTable table = styledTable(model);
        history.add(tablePane(table, 330));
        history.add(Box.createVerticalStrut(18));
        history.add(label("Days recorded: " + logs.size(), 16, Font.BOLD, GREEN));
        history.add(Box.createVerticalStrut(9));
        history.add(label("Select a row, then open that day's dashboard.", 13, Font.PLAIN, MUTED));
        history.add(Box.createVerticalStrut(14));
        PillButton choose = new PillButton("Open selected day", GREEN, BG);
        choose.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showError("Select a date row first."); return; }
            changeDate(LocalDate.parse(model.getValueAt(table.convertRowIndexToModel(row), 0).toString()));
            showPage("Dashboard");
        });
        history.add(choose);
        history.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(history);
        return root;
    }

    private JPanel goalsPage() {
        JPanel root = pageBase("Daily goals", "Set realistic targets that fit your personal routine.");
        RoundedPanel entry = formCard("YOUR PROFILE & TARGETS");
        JTextField name = field(user.getName());
        JTextField cal = field(String.valueOf(user.getCalorieGoal()));
        JTextField protein = field(format(user.getProteinGoal()));
        JTextField carbs = field(format(user.getCarbGoal()));
        JTextField fat = field(format(user.getFatGoal()));
        addFormRow(entry, "Display name", name);
        addFormRow(entry, "Calorie goal (kcal)", cal);
        addFormRow(entry, "Protein goal (g)", protein);
        addFormRow(entry, "Carb goal (g)", carbs);
        addFormRow(entry, "Fat goal (g)", fat);
        PillButton saveGoals = new PillButton("Save your goals", GREEN, BG);
        saveGoals.addActionListener(e -> {
            try {
                String displayName = required(name.getText(), "Display name");
                int calories = parseInt(cal.getText(), "Calorie goal", 1);
                double p = parseDouble(protein.getText(), "Protein goal", 0);
                double c = parseDouble(carbs.getText(), "Carb goal", 0);
                double f = parseDouble(fat.getText(), "Fat goal", 0);
                user = new User(displayName, calories, p, c, f);
                save(); showPage("Goals");
                JOptionPane.showMessageDialog(this, "Your goals were saved.",
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
        });
        entry.add(saveGoals);
        entry.setMaximumSize(new Dimension(570, 700));
        entry.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(entry);
        root.add(Box.createVerticalStrut(15));
        root.add(label("Everything is stored locally on your computer. No signup or subscription.",
                13, Font.PLAIN, MUTED));
        return root;
    }

    private static RoundedPanel formCard(String title) {
        RoundedPanel card = new RoundedPanel(PANEL, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 22, 24, 22));
        JLabel heading = label(title, 13, Font.BOLD, GREEN);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(18));
        return card;
    }

    private static void addFormRow(JPanel panel, String title, JComponent control) {
        JLabel lbl = label(title, 12, Font.BOLD, MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        control.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(control);
        panel.add(Box.createVerticalStrut(13));
    }

    private static JTextField field() { return field(""); }
    private static JTextField field(String initial) {
        JTextField f = new JTextField(initial);
        f.setFont(UI);
        f.setForeground(TEXT);
        f.setCaretColor(GREEN);
        f.setBackground(PANEL2);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PANEL2, 1), new EmptyBorder(9, 11, 9, 11)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return f;
    }
    private static JComboBox<String> combo(String... items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(UI);
        box.setBackground(PANEL2);
        box.setForeground(TEXT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 41));
        return box;
    }
    private static JLabel label(String text, int size, int weight, Color color) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("Segoe UI", weight, size));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
    private static JPanel transparentVertical() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }
    private static DefaultTableModel nonEditableTable(String... headings) {
        return new DefaultTableModel(headings, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }
    private static JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setGridColor(PANEL2);
        table.setSelectionBackground(new Color(44, 99, 88));
        table.setSelectionForeground(TEXT);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(GREEN);
        table.getTableHeader().setBackground(PANEL2);
        table.getTableHeader().setPreferredSize(new Dimension(0, 43));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                        boolean sel, boolean focus, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                label.setBackground(sel ? new Color(44, 99, 88) : PANEL);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(0, 10, 0, 6));
                return label;
            }
        });
        return table;
    }
    private static JScrollPane tablePane(JTable table, int height) {
        JScrollPane s = new JScrollPane(table);
        s.setPreferredSize(new Dimension(520, height));
        s.setBorder(BorderFactory.createLineBorder(PANEL2));
        s.getViewport().setBackground(PANEL);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        return s;
    }
    private DailyLog findDay(LocalDate date) {
        for (DailyLog log : logs) if (log.getDate().equals(date)) return log;
        return null;
    }
    private DailyLog getOrCreateDay(LocalDate date) {
        DailyLog log = findDay(date);
        if (log == null) { log = new DailyLog(date); logs.add(log); }
        return log;
    }
    private void save() {
        try { DataManager.save(user, logs); }
        catch (IOException ex) { JOptionPane.showMessageDialog(this,
                "Changes were made in memory, but saving failed:\n" + ex.getMessage(),
                "Save error", JOptionPane.ERROR_MESSAGE); }
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your entry", JOptionPane.WARNING_MESSAGE);
    }
    private static String required(String val, String name) {
        String s = val.trim();
        if (s.isEmpty()) throw new IllegalArgumentException(name + " cannot be empty.");
        if (s.length() > 100) throw new IllegalArgumentException(name + " must be 100 characters or fewer.");
        return s;
    }
    private static int parseInt(String val, String field, int minimum) {
        try {
            int value = Integer.parseInt(val.trim());
            if (value < minimum) throw new IllegalArgumentException(field + " must be at least " + minimum + ".");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }
    private static double parseDouble(String val, String field, double minimum) {
        try {
            double value = Double.parseDouble(val.trim());
            if (!Double.isFinite(value) || value < minimum)
                throw new IllegalArgumentException(field + " must be a finite number of at least " + minimum + ".");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a valid number.");
        }
    }
    private static String format(int v) { return String.format("%,d", v); }
    private static String format(double v) {
        return v == Math.rint(v) ? String.format("%,.0f", v) : String.format("%,.1f", v);
    }
    private static String clip(String str, int max) { return str.length() > max ? str.substring(0, max-1) + "…" : str; }

    /** Rounded visual card, painted with standard Swing. */
    private static final class RoundedPanel extends JPanel {
        private final Color color; private final int radius;
        RoundedPanel(Color color, int radius) { this.color=color; this.radius=radius; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose(); super.paintComponent(g);
        }
    }
    /** Rounded clickable action / navigation button. */
    private static final class PillButton extends JButton {
        private final Color bg;
        PillButton(String text, Color bg, Color fg) {
            super(text); this.bg=bg;
            setForeground(fg); setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false);
            setOpaque(false); setBorder(new EmptyBorder(11, 15, 11, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
            g2.dispose(); super.paintComponent(g);
        }
    }
    /** A real graphical progress bar, with a red end cap when the goal is exceeded. */
    private static final class MeterBar extends JComponent {
        private final double value, goal; private final Color accent;
        MeterBar(double value, double goal, Color accent) {
            this.value=value; this.goal=goal; this.accent=accent;
            setPreferredSize(new Dimension(320, 12));
            setMinimumSize(new Dimension(40, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();
            g2.setColor(PANEL2);g2.fillRoundRect(0,0,w,h,h,h);
            if (goal > 0 && value > 0) {
                int filled=(int)Math.round(Math.min(1d, value/goal)*w);
                g2.setColor(accent);
                g2.fill(new RoundRectangle2D.Float(0,0,filled,h,h,h));
                if (value>goal) {
                    g2.setColor(RED);g2.fillRoundRect(Math.max(0,w-36),0,Math.min(36,w),h,h,h);
                }
            }
            g2.dispose();
        }
    }
}
