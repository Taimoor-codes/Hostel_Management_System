package hostel.controllers;

import hostel.dao.PolicyDAO;
import java.util.HashMap;
import java.util.Map;

public class PolicyController {

    private static final PolicyDAO dao = new PolicyDAO();

    // Load from DB, fall back to defaults if DB fails
    private static final HashMap<String, String> policies = new HashMap<>();

    static {
        Map<String, String> dbPolicies = dao.getPolicy();
        if (!dbPolicies.isEmpty()) {
            policies.put("maxLeaveDays",           String.valueOf(dbPolicies.getOrDefault("maxLeaveDays", "10")));
            policies.put("maxRoomChanges",          String.valueOf(dbPolicies.getOrDefault("maxRoomChanges", "2")));
            policies.put("messCutoffTime",          dbPolicies.getOrDefault("messCutoffTime", "08:30 AM"));
            policies.put("baseMessCharges",         "Rs. " + dbPolicies.getOrDefault("perMealCharge", "8000"));
            policies.put("penaltyRoomChangeExcess", "Rs. 500");
            policies.put("penaltyPropertyDamage",   "Rs. 1000");
        } else {
            policies.put("maxLeaveDays",           "10");
            policies.put("maxRoomChanges",          "2");
            policies.put("messCutoffTime",          "08:30 AM");
            policies.put("baseMessCharges",         "Rs. 8000");
            policies.put("penaltyRoomChangeExcess", "Rs. 500");
            policies.put("penaltyPropertyDamage",   "Rs. 1000");
        }
    }

    public static String getPolicy(String key) {
        return policies.getOrDefault(key, "");
    }

    public static void updatePolicy(String key, String value) {
        policies.put(key, value);

        // Sync to DB for relevant keys
        try {
            int maxLeave   = Integer.parseInt(policies.get("maxLeaveDays").replaceAll("[^0-9]", ""));
            int maxRooms   = Integer.parseInt(policies.get("maxRoomChanges").replaceAll("[^0-9]", ""));
            dao.updatePolicy(maxLeave, maxRooms);
        } catch (NumberFormatException e) {
            System.err.println("[PolicyController] updatePolicy parse error: " + e.getMessage());
        }
    }

    public static Map<String, String> getAllPolicies() {
        return new HashMap<>(policies);
    }
}