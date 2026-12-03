
package com.mycompany.softwareproject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PerformanceTest {
     @Test
    void testScheduleCreationPerformance() {
        int totalSchedules = 10000;
        long startTime = System.nanoTime();
        for (int i = 0; i < totalSchedules; i++) {
            Schedule schedule = new Schedule(
                    "Train " + i,
                    "Riyadh - Jeddah",
                    50
            );
            assertNotNull(schedule);
        }
        long endTime = System.nanoTime();
        double totalTimeMs =
                (endTime - startTime) / 1_000_000.0;
        double averageTimeMs =
                totalTimeMs / totalSchedules;
        System.out.println("===== PERFORMANCE TEST =====");
        System.out.println("Total schedules: " + totalSchedules);
        System.out.printf(
                java.util.Locale.US,
                "Total execution time: %.4f ms%n",
                totalTimeMs
        );
        System.out.printf(
                java.util.Locale.US,
                "Average creation time: %.6f ms%n",
                averageTimeMs
        );
        assertTrue(totalTimeMs > 0);
    }

}
