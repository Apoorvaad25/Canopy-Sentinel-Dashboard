package com.erc.canopysentinalg.data;

import com.erc.canopysentinalg.model.DeforestationAlert;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MockSatelliteDataProvider {
    private static final Random random = new Random();
    private static final String[] REGIONS = {
        "Amazon Rainforest", "Congo Basin", "Borneo Forest",
        "Sumatra Rainforest", "New Guinea Forest"
    };

    // Mock NDVI values (Normalized Difference Vegetation Index)
    // Healthy vegetation: 0.6 to 0.9
    // Sparse vegetation: 0.2 to 0.5
    // No vegetation: < 0.1
    public static double generateNDVI() {
        return 0.1 + (random.nextDouble() * 0.8); // Range: 0.1 to 0.9
    }

    public static List<DeforestationAlert> generateMockAlerts() {
        List<DeforestationAlert> alerts = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        
        // Generate 5 random alerts
        for (int i = 0; i < 5; i++) {
            String region = REGIONS[random.nextInt(REGIONS.length)];
            double area = 1.0 + (random.nextDouble() * 9.0); // 1.0 to 10.0 hectares
            String timestamp = sdf.format(new Date());
            
            // Generate random coordinates within reasonable ranges
            double latitude = -10.0 + (random.nextDouble() * 20.0); // -10 to 10 degrees
            double longitude = -60.0 + (random.nextDouble() * 120.0); // -60 to 60 degrees
            double ndvi = generateNDVI();

            alerts.add(new DeforestationAlert(region, area, timestamp, latitude, longitude, ndvi));
        }
        
        return alerts;
    }

    public static double[] getForestHealthStats() {
        // Returns [totalArea, deforestedArea, healthyForestPercentage]
        double totalArea = 1000000.0; // 1 million hectares
        double deforestedArea = 5000.0 + (random.nextDouble() * 5000.0); // 5000-10000 hectares
        double healthyPercentage = 75.0 + (random.nextDouble() * 15.0); // 75-90%
        
        return new double[]{totalArea, deforestedArea, healthyPercentage};
    }
} 