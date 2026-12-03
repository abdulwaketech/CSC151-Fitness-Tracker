/** Parent class: all workouts have a name and duration. */
public abstract class Workout {
    private String name;
    private int durationMinutes;

    public Workout(String name, int durationMinutes) {
        this.name = name;
        this.durationMinutes = durationMinutes;
    }

    public String getName() { return name; }
    public int getDurationMinutes() { return durationMinutes; }

    /** Polymorphism: each subclass describes its own type of workout. */
    public abstract String getDescription();
}
