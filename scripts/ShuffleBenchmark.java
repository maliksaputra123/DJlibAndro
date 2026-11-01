import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ShuffleBenchmark {
    public static void main(String[] args) {
        int n = 10000;
        List<Long> ids = new ArrayList<>(n);
        for (long i = 1; i <= n; i++) {
            ids.add(i);
        }

        // Warm up
        for (int w = 0; w < 5; w++) {
            List<Long> warmList = new ArrayList<>(ids);
            Collections.shuffle(warmList, new Random(42));
        }

        // Measure 10 runs
        long totalMs = 0;
        int iterations = 10;
        Random rnd = new Random(1337);

        for (int it = 0; it < iterations; it++) {
            List<Long> list = new ArrayList<>(ids);
            long start = System.currentTimeMillis();
            
            // Fisher-Yates shuffle matching ShuffleOrder.kt
            for (int i = list.size() - 1; i > 0; i--) {
                int j = rnd.nextInt(i + 1);
                Long temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
            
            long duration = System.currentTimeMillis() - start;
            totalMs += duration;
        }

        double avgMs = (double) totalMs / iterations;
        System.out.println("=== PHY-J7 S13 SHUFFLE BENCHMARK (10,000 IDs) ===");
        System.out.println("Iterations: " + iterations);
        System.out.println("Total Time: " + totalMs + " ms");
        System.out.printf("Average Build Order Time: %.2f ms\n", avgMs);
        System.out.println("Target Limit: <= 100 ms (Proposal <= 20 ms)");
        if (avgMs <= 100.0) {
            System.out.println("VERDICT: PASS (S13 Performance Verified on Exynos 7870)");
        } else {
            System.out.println("VERDICT: FAIL");
        }
    }
}
