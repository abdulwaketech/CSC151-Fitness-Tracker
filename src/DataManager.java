import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;

/** Saves and loads the tracker from a simple, readable text file. */
public class DataManager {
    public static final String FILE_NAME = "fittrack_data.txt";

    /** A small container for the information we loaded from the file. */
    public static class SavedData {
        public User user;
        public ArrayList<DailyLog> logs;

        public SavedData(User user, ArrayList<DailyLog> logs) {
            this.user = user;
            this.logs = logs;
        }
    }

    public static void save(User user, ArrayList<DailyLog> logs) throws IOException {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILE_NAME)))) {
            out.println("USER|" + clean(user.getName()) + "|" + user.getCalorieGoal()
                    + "|" + user.getProteinGoal() + "|" + user.getCarbGoal()
                    + "|" + user.getFatGoal());

            for (DailyLog log : logs) {
                out.println("DAY|" + log.getDate());

                for (Food food : log.getFoods()) {
                    out.println("FOOD|" + clean(food.getName()) + "|" + clean(food.getMeal())
                            + "|" + food.getCalories() + "|" + food.getProtein()
                            + "|" + food.getCarbs() + "|" + food.getFats());
                }

                for (Workout workout : log.getWorkouts()) {
                    if (workout instanceof CardioWorkout) {
                        CardioWorkout cardio = (CardioWorkout) workout;
                        out.println("CARDIO|" + clean(cardio.getName()) + "|"
                                + cardio.getDurationMinutes() + "|" + cardio.getDistanceKm());
                    } else if (workout instanceof StrengthWorkout) {
                        StrengthWorkout strength = (StrengthWorkout) workout;
                        out.println("STRENGTH|" + clean(strength.getName()) + "|"
                                + strength.getDurationMinutes() + "|" + strength.getSets()
                                + "|" + strength.getReps());
                    }
                }
            }

            if (out.checkError()) {
                throw new IOException("Could not write all information to " + FILE_NAME);
            }
        }
    }

    public static SavedData load() throws IOException {
        if (!new File(FILE_NAME).exists()) return null;

        User user = null;
        ArrayList<DailyLog> logs = new ArrayList<>();
        DailyLog currentDay = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                try {
                    switch (parts[0]) {
                        case "USER":
                            user = new User(parts[1], Integer.parseInt(parts[2]),
                                    Double.parseDouble(parts[3]), Double.parseDouble(parts[4]),
                                    Double.parseDouble(parts[5]));
                            break;
                        case "DAY":
                            currentDay = new DailyLog(LocalDate.parse(parts[1]));
                            logs.add(currentDay);
                            break;
                        case "FOOD":
                            if (currentDay == null) throw new IllegalArgumentException("Missing DAY");
                            currentDay.addFood(new Food(parts[1], parts[2], Integer.parseInt(parts[3]),
                                    Double.parseDouble(parts[4]), Double.parseDouble(parts[5]),
                                    Double.parseDouble(parts[6])));
                            break;
                        case "CARDIO":
                            if (currentDay == null) throw new IllegalArgumentException("Missing DAY");
                            currentDay.addWorkout(new CardioWorkout(parts[1], Integer.parseInt(parts[2]),
                                    Double.parseDouble(parts[3])));
                            break;
                        case "STRENGTH":
                            if (currentDay == null) throw new IllegalArgumentException("Missing DAY");
                            currentDay.addWorkout(new StrengthWorkout(parts[1], Integer.parseInt(parts[2]),
                                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
                            break;
                        default:
                            throw new IllegalArgumentException("Unknown record type");
                    }
                } catch (RuntimeException error) {
                    throw new IOException("Invalid saved data: " + line, error);
                }
            }
        }

        if (user == null) throw new IOException("Saved file is missing the user profile.");
        return new SavedData(user, logs);
    }

    // A | character separates fields in our text file, so replace it in names.
    private static String clean(String text) {
        return text.replace('|', '/').replace('\n', ' ').replace('\r', ' ');
    }
}
