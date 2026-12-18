import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** UC13: times every strategy on the same input. */
public final class PerformanceBenchmark {

    public record Result(String name, long averageNanos) { }

    private PerformanceBenchmark() { }

    /** A palindrome of the given length, which is the worst case (every character is compared). */
    public static String palindromeOfLength(int length) {
        StringBuilder half = new StringBuilder();
        for (int i = 0; i < length / 2; i++) half.append((char) ('a' + i % 26));
        StringBuilder full = new StringBuilder(half);
        if (length % 2 == 1) full.append('x');
        full.append(new StringBuilder(half).reverse());
        return full.toString();
    }

    /**
     * Runs each strategy warmupRounds times (so the JVM can optimize it), then times rounds runs.
     * Results are sorted fastest first. Exact numbers differ by machine and by run.
     */
    public static List<Result> run(String normalizedInput, int warmupRounds, int rounds) {
        List<Result> results = new ArrayList<>();
        for (PalindromeStrategy s : PalindromeStrategies.all()) {
            for (int i = 0; i < warmupRounds; i++) s.check(normalizedInput);
            long start = System.nanoTime();
            for (int i = 0; i < rounds; i++) s.check(normalizedInput);
            long total = System.nanoTime() - start;
            results.add(new Result(s.name(), total / rounds));
        }
        results.sort(Comparator.comparingLong(Result::averageNanos));
        return results;
    }
}
