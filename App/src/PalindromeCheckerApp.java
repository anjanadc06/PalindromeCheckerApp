import java.util.Scanner;

/**
 * Entry point.
 *   java -cp out PalindromeCheckerApp           interactive menu
 *   java -cp out PalindromeCheckerApp --demo    sample words through every strategy
 */
public class PalindromeCheckerApp {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            runDemo();
            return;
        }
        new PalindromeMenu(new Scanner(System.in)).run();
    }

    private static void runDemo() {
        String[] samples = {
                "madam", "level", "hello", "A man, a plan, a canal: Panama", "Was it a car or a cat I saw?", "12321"
        };
        for (String text : samples) {
            System.out.println("\n\"" + text + "\"");
            for (PalindromeStrategy s : PalindromeStrategies.all()) {
                boolean ok = new PalindromeService(s).isPalindrome(text);
                System.out.printf("  %-15s -> %s%n", s.name(), ok);
            }
        }
        System.out.println("\nPerformance on a 2000-character palindrome:");
        for (PerformanceBenchmark.Result r :
                PerformanceBenchmark.run(PerformanceBenchmark.palindromeOfLength(2000), 300, 1000)) {
            System.out.printf("  %-15s %8d ns%n", r.name(), r.averageNanos());
        }
    }
}
