import java.util.*;

/** Dependency-free tests. Run: java -cp out PalindromeTests (exit code 1 on failure). */
public class PalindromeTests {

    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        everyStrategyOnKnownInputs();
        strategiesHandleNonAsciiLetters();
        strategiesAgreeWithReferenceOnRandomInput();
        normalizerCases();
        serviceCases();
        serviceStrategySwitching();
        recursiveStrategyReportsTooLongInput();
        benchmarkCoversEveryStrategy();
        menuEndToEnd();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    static boolean reference(String s) {
        return new StringBuilder(s).reverse().toString().equals(s);
    }

    static void everyStrategyOnKnownInputs() {
        String[] yes = {"a", "aa", "aba", "abba", "madam", "level", "noon", "racecar", "12321"};
        String[] no = {"ab", "abc", "abca", "hello", "abcdba", "12345"};
        for (PalindromeStrategy s : PalindromeStrategies.all()) {
            boolean ok = true;
            for (String t : yes) ok &= s.check(t);
            for (String t : no) ok &= !s.check(t);
            check(s.name() + ": known palindromes and non-palindromes", ok);
        }
    }

    static void strategiesHandleNonAsciiLetters() {
        for (PalindromeStrategy s : PalindromeStrategies.all()) {
            check(s.name() + ": accented letters (\u0142a\u0142)", s.check("\u0142a\u0142"));
        }
    }

    static void strategiesAgreeWithReferenceOnRandomInput() {
        Random rnd = new Random(42);
        List<String> samples = new ArrayList<>();
        for (int i = 0; i < 2000; i++) {
            int len = 1 + rnd.nextInt(12);
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < len; j++) sb.append((char) ('a' + rnd.nextInt(2)));   // small alphabet: many palindromes
            samples.add(sb.toString());
        }
        for (PalindromeStrategy s : PalindromeStrategies.all()) {
            boolean agree = true;
            for (String t : samples) agree &= s.check(t) == reference(t);
            check(s.name() + ": agrees with reference on 2000 random strings", agree);
        }
    }

    static void normalizerCases() {
        check("normalizer lower-cases", TextNormalizer.normalize("RaceCar").equals("racecar"));
        check("normalizer drops spaces and punctuation",
                TextNormalizer.normalize("A man, a plan, a canal: Panama").equals("amanaplanacanalpanama"));
        check("normalizer keeps digits", TextNormalizer.normalize("1 2-3").equals("123"));
        check("normalizer of punctuation only is empty", TextNormalizer.normalize("?! ...").isEmpty());
    }

    static void serviceCases() {
        PalindromeService svc = new PalindromeService(new PalindromeStrategies.TwoPointer());
        check("service: classic sentence", svc.isPalindrome("A man, a plan, a canal: Panama"));
        check("service: mixed case", svc.isPalindrome("RaceCar"));
        check("service: question sentence", svc.isPalindrome("Was it a car or a cat I saw?"));
        check("service: not a palindrome", !svc.isPalindrome("hello world"));
        check("service: null is false", !svc.isPalindrome(null));
        check("service: empty is false", !svc.isPalindrome(""));
        check("service: only punctuation is false", !svc.isPalindrome("!!! ..."));
        check("service: single letter is a palindrome", svc.isPalindrome("x"));
    }

    static void serviceStrategySwitching() {
        PalindromeService svc = new PalindromeService(new PalindromeStrategies.StackBased());
        boolean allAgree = true;
        for (PalindromeStrategy s : PalindromeStrategies.all()) {
            svc.setStrategy(s);
            allAgree &= svc.isPalindrome("Never odd or even") && !svc.isPalindrome("Never odd or odd");
        }
        check("service gives the same answer with every strategy", allAgree);
        boolean rejected = false;
        try { svc.setStrategy(null); } catch (IllegalArgumentException e) { rejected = true; }
        check("service rejects a null strategy", rejected);
    }

    static void recursiveStrategyReportsTooLongInput() {
        PalindromeService svc = new PalindromeService(new PalindromeStrategies.Recursive());
        String huge = PerformanceBenchmark.palindromeOfLength(2_000_000);
        boolean friendly = false;
        try { svc.isPalindrome(huge); } catch (IllegalArgumentException e) { friendly = true; }
        check("recursive: huge input gives a clear error, not a crash", friendly);
        svc.setStrategy(new PalindromeStrategies.TwoPointer());
        check("two pointer handles the same huge input", svc.isPalindrome(huge));
    }

    static void benchmarkCoversEveryStrategy() {
        String input = PerformanceBenchmark.palindromeOfLength(500);
        check("benchmark input is a palindrome of the right length",
                input.length() == 500 && reference(input));
        check("odd-length benchmark input is a palindrome too",
                reference(PerformanceBenchmark.palindromeOfLength(501)));
        List<PerformanceBenchmark.Result> results = PerformanceBenchmark.run(input, 5, 20);
        check("benchmark returns one result per strategy",
                results.size() == PalindromeStrategies.all().size());
        boolean sorted = true;
        for (int i = 1; i < results.size(); i++) {
            sorted &= results.get(i - 1).averageNanos() <= results.get(i).averageNanos();
        }
        check("benchmark results are sorted fastest first", sorted);
    }

    static void menuEndToEnd() {
        // check one (Deque), check all, junk option, bad strategy number, compare, exit
        String script = String.join("\n",
                "1", "Was it a car or a cat I saw?", "5",
                "2", "hello",
                "abc",
                "1", "level", "99",
                "3",
                "0") + "\n";
        java.io.PrintStream original = System.out;
        java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(captured));
        try {
            new PalindromeMenu(new Scanner(script)).run();
            new PalindromeMenu(new Scanner("")).run();      // input closes immediately
        } finally {
            System.setOut(original);
        }
        String out = captured.toString();
        check("menu: one-strategy result shown", out.contains("Result (Deque): palindrome"));
        check("menu: all-strategies result shown for non-palindrome", out.contains("Recursive") && out.contains("not a palindrome"));
        check("menu: junk option handled", out.contains("Please enter 0, 1, 2 or 3."));
        check("menu: bad strategy number handled", out.contains("Please pick a number from 1 to 7."));
        check("menu: performance comparison printed", out.contains(" ns"));
        check("menu: exits cleanly", out.contains("Goodbye!"));
    }
}
