// language: Java, file: app/src/main/java/com/carid/PriceLookup.java
package com.carid;

import java.util.*;

public class PriceLookup {
    private static final Map<String, int[]> PRICES = new HashMap<>();
    static {
        PRICES.put("sports car", new int[]{1_500_000, 25_000_000});
        PRICES.put("convertible", new int[]{1_000_000, 15_000_000});
        PRICES.put("sedan", new int[]{400_000, 4_000_000});
        PRICES.put("station wagon", new int[]{500_000, 3_500_000});
        PRICES.put("suv", new int[]{800_000, 6_000_000});
        PRICES.put("jeep", new int[]{700_000, 5_000_000});
        PRICES.put("pickup", new int[]{600_000, 4_000_000});
        PRICES.put("van", new int[]{500_000, 3_000_000});
        PRICES.put("minivan", new int[]{500_000, 3_000_000});
        PRICES.put("limousine", new int[]{2_000_000, 20_000_000});
        PRICES.put("cab", new int[]{400_000, 2_000_000});
        PRICES.put("police van", new int[]{500_000, 2_000_000});
        PRICES.put("tow truck", new int[]{500_000, 3_000_000});
        PRICES.put("truck", new int[]{1_000_000, 8_000_000});
        PRICES.put("trailer", new int[]{100_000, 1_000_000});
        PRICES.put("car", new int[]{300_000, 5_000_000});
        PRICES.put("default", new int[]{100_000, 3_000_000});
    }

    public static int[] range(String label) {
        String l = label.toLowerCase();
        for (Map.Entry<String, int[]> e : PRICES.entrySet()) {
            if (l.contains(e.getKey())) return e.getValue();
        }
        return PRICES.get("default");
    }

    public static boolean isVehicle(String label) {
        String l = label.toLowerCase();
        return l.contains("car") || l.contains("sedan") || l.contains("suv")
            || l.contains("jeep") || l.contains("pickup") || l.contains("van")
            || l.contains("truck") || l.contains("trailer") || l.contains("cab")
            || l.contains("convertible") || l.contains("wagon")
            || l.contains("limousine") || l.contains("tow")
            || l.contains("police") || l.contains("minivan");
    }
}
