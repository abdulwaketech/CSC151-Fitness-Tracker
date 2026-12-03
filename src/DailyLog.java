import java.time.LocalDate;
import java.util.ArrayList;

/** Stores all food and workouts recorded on one calendar day. */
public class DailyLog {
    private LocalDate date;
    private ArrayList<Food> foods;
    private ArrayList<Workout> workouts;

    public DailyLog(LocalDate date) {
        this.date = date;
        foods = new ArrayList<>();
        workouts = new ArrayList<>();
    }

    public LocalDate getDate() { return date; }
    public ArrayList<Food> getFoods() { return foods; }
    public ArrayList<Workout> getWorkouts() { return workouts; }

    public void addFood(Food food) { foods.add(food); }
    public void addWorkout(Workout workout) { workouts.add(workout); }

    public int getTotalCalories() {
        int total = 0;
        for (Food food : foods) total += food.getCalories();
        return total;
    }

    public double getTotalProtein() {
        double total = 0;
        for (Food food : foods) total += food.getProtein();
        return total;
    }

    public double getTotalCarbs() {
        double total = 0;
        for (Food food : foods) total += food.getCarbs();
        return total;
    }

    public double getTotalFats() {
        double total = 0;
        for (Food food : foods) total += food.getFats();
        return total;
    }

    public int getTotalWorkoutMinutes() {
        int total = 0;
        for (Workout workout : workouts) total += workout.getDurationMinutes();
        return total;
    }
}
