/** A cardio workout stores distance in kilometers. */
public class CardioWorkout extends Workout {
    private double distanceKm;

    public CardioWorkout(String name, int durationMinutes, double distanceKm) {
        super(name, durationMinutes);
        this.distanceKm = distanceKm;
    }

    public double getDistanceKm() { return distanceKm; }

    @Override
    public String getDescription() {
        return String.format("[Cardio] %s - %d min, %.1f km",
                getName(), getDurationMinutes(), distanceKm);
    }
}
