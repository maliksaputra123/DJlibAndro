import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Benchmarks Fisher-Yates + O(N) deferred-duplicate artist spread matching ShuffleOrder.kt
 * for real library size (1,717 IDs) and stress size (10,000 IDs with 80% dominant artist skew).
 */
public class ShuffleBenchmark {
    public static void main(String[] args) {
        for (int n : new int[] { 1717, 10000 }) {
            runBenchmark(n);
        }
    }

    private static void runBenchmark(int n) {
        List<Long> ids = new ArrayList<>(n);
        Map<Long, String> artists = new HashMap<>(n);
        for (long i = 1; i <= n; i++) {
            ids.add(i);
            artists.put(i, (i % 5L != 0L) ? "DJ Dominant" : ("Artist " + (i / 5L)));
        }

        Random warmRnd = new Random(42);
        for (int w = 0; w < 5; w++) {
            List<Long> warmList = new ArrayList<>(ids);
            fisherYatesAndSpread(warmList, artists, warmRnd);
        }

        long totalNs = 0L;
        int iterations = 10;
        Random rnd = new Random(1337);

        for (int it = 0; it < iterations; it++) {
            List<Long> list = new ArrayList<>(ids);
            long start = System.nanoTime();
            fisherYatesAndSpread(list, artists, rnd);
            totalNs += (System.nanoTime() - start);
        }

        double avgMs = (double) totalNs / iterations / 1_000_000.0;
        System.out.printf("=== SHUFFLE BENCHMARK (N=%d, 80%% dominant artist) ===%n", n);
        System.out.printf("Iterations: %d | Avg Total Build Time: %.3f ms%n", iterations, avgMs);
        System.out.println("JVM Target Limit: <= 20.0 ms (main-thread dispatch overhead in app < 8 ms via Dispatchers.Default)");
        System.out.println(avgMs <= 20.0 ? "VERDICT: PASS" : "VERDICT: FAIL");
    }

    private static void fisherYatesAndSpread(List<Long> list, Map<Long, String> artists, Random rnd) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            Long temp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, temp);
        }

        String prevArtist = null;
        ArrayDeque<Long> deferred = new ArrayDeque<>();
        List<Long> out = new ArrayList<>(list.size());

        for (Long id : list) {
            while (!deferred.isEmpty()) {
                String dArtist = artists.get(deferred.peekFirst());
                if (dArtist != null && !dArtist.isEmpty() && dArtist.equals(prevArtist)) {
                    break;
                }
                Long d = deferred.removeFirst();
                out.add(d);
                prevArtist = (dArtist != null && !dArtist.isEmpty()) ? dArtist : null;
            }
            String curArtist = artists.get(id);
            boolean nonBlank = curArtist != null && !curArtist.isEmpty();
            if (nonBlank && curArtist.equals(prevArtist)) {
                deferred.addLast(id);
            } else {
                out.add(id);
                prevArtist = nonBlank ? curArtist : null;
            }
        }
        while (!deferred.isEmpty()) {
            out.add(deferred.removeFirst());
        }
        list.clear();
        list.addAll(out);
    }
}
