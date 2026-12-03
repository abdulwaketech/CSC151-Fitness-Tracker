/** Stores a user's name and daily nutrition goals. */
public class User {
    private String name;
    private int calorieGoal;
    private double proteinGoal;
    private double carbGoal;
    private double fatGoal;

    public User(String name, int calorieGoal, double proteinGoal, double carbGoal, double fatGoal) {
        this.name = name;
        this.calorieGoal = calorieGoal;
        this.proteinGoal = proteinGoal;
        this.carbGoal = carbGoal;
        this.fatGoal = fatGoal;
    }

    public String getName() { return name; }
    public int getCalorieGoal() { return calorieGoal; }
    public double getProteinGoal() { return proteinGoal; }
    public double getCarbGoal() { return carbGoal; }
    public double getFatGoal() { return fatGoal; }

    public void setGoals(int calories, double protein, double carbs, double fats) {
        calorieGoal = calories;
        proteinGoal = protein;
        carbGoal = carbs;
        fatGoal = fats;
    }
}
