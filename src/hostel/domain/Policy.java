package hostel.domain;

/**
 * Singleton — holds all system policy values.
 * GoF Pattern: Singleton
 * GRASP: Information Expert (owns all rule data)
 */
public class Policy {
    private static Policy instance = null;

    private int    maxLeaveDays    = 10;
    private int    maxRoomChanges  = 2;
    private String mealCutoffTime  = "09:00";
    private double perMealCharge   = 150.0;
    private double perMealFoodUnit = 0.5;

    private Policy() {}

    public static Policy getInstance() {
        if (instance == null) instance = new Policy();
        return instance;
    }

    // Getters
    public int    getMaxLeaveDays()    { return maxLeaveDays; }
    public int    getMaxRoomChanges()  { return maxRoomChanges; }
    public String getMealCutoffTime()  { return mealCutoffTime; }
    public double getPerMealCharge()   { return perMealCharge; }
    public double getPerMealFoodUnit() { return perMealFoodUnit; }

    // Setters (called by PolicyController after DB load)
    public void setMaxLeaveDays(int v)     { this.maxLeaveDays    = v; }
    public void setMaxRoomChanges(int v)   { this.maxRoomChanges  = v; }
    public void setMealCutoffTime(String v){ this.mealCutoffTime  = v; }
    public void setPerMealCharge(double v) { this.perMealCharge   = v; }
    public void setPerMealFoodUnit(double v){ this.perMealFoodUnit = v; }
}