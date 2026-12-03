/** A single food diary entry with nutrition information. */
public class Food {
    private String name;
    private String meal;
    private int calories;
    private double protein;
    private double carbs;
    private double fats;

    public Food(String name, String meal, int calories, double protein, double carbs, double fats) {
        this.name = name;
        this.meal = meal;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }

    public String getName() { return name; }
    public String getMeal() { return meal; }
    public int getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFats() { return fats; }
}
