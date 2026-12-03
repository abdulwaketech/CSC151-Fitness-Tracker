/** A strength workout stores sets and repetitions. */
public class StrengthWorkout extends Workout {
    private int sets;
    private int reps;

    public StrengthWorkout(String name, int durationMinutes, int sets, int reps) {
        super(name, durationMinutes);
        this.sets = sets;
        this.reps = reps;
    }

    public int getSets() { return sets; }
    public int getReps() { return reps; }

    @Override
    public String getDescription() {
        return String.format("[Strength] %s - %d min, %d sets x %d reps",
                getName(), getDurationMinutes(), sets, reps);
    }
}
