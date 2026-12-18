import java.util.List;
import java.util.Scanner;

/** Interactive text menu on top of PalindromeService. */
public class PalindromeMenu {

    private final Scanner in;
    private final List<PalindromeStrategy> strategies = PalindromeStrategies.all();

    public PalindromeMenu(Scanner in) {
        this.in = in;
    }

    public void run() {
        System.out.println("=====================================");
        System.out.println("   Welcome to the Palindrome Checker");
        System.out.println("=====================================");
        while (true) {
            System.out.println("\n1. Check text with one strategy");
            System.out.println("2. Check text with ALL strategies");
            System.out.println("3. Compare strategy performance");
            System.out.println("0. Exit");
            String choice = ask("Choose an option: ");
            if (choice == null) return;
            switch (choice) {
                case "1" -> checkOne();
                case "2" -> checkAll();
                case "3" -> compare();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Please enter 0, 1, 2 or 3.");
            }
        }
    }

    private void checkOne() {
        String text = ask("Text to check: ");
        if (text == null) return;
        System.out.println("Strategies:");
        for (int i = 0; i < strategies.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + strategies.get(i).name());
        }
        String pick = ask("Strategy number: ");
        if (pick == null) return;
        try {
            PalindromeStrategy s = strategies.get(Integer.parseInt(pick) - 1);
            report(text, new PalindromeService(s));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("Please pick a number from 1 to " + strategies.size() + ".");
        }
    }

    private void checkAll() {
        String text = ask("Text to check: ");
        if (text == null) return;
        System.out.println("Cleaned text: \"" + TextNormalizer.normalize(text) + "\"");
        for (PalindromeStrategy s : strategies) {
            try {
                boolean ok = new PalindromeService(s).isPalindrome(text);
                System.out.printf("  %-15s -> %s%n", s.name(), ok ? "palindrome" : "not a palindrome");
            } catch (IllegalArgumentException e) {
                System.out.printf("  %-15s -> %s%n", s.name(), e.getMessage());
            }
        }
    }

    private void report(String text, PalindromeService service) {
        try {
            boolean ok = service.isPalindrome(text);
            System.out.println("Cleaned text: \"" + TextNormalizer.normalize(text) + "\"");
            if (TextNormalizer.normalize(text).isEmpty()) {
                System.out.println("Nothing to check: the text has no letters or digits.");
            } else {
                System.out.println("Result (" + service.getStrategy().name() + "): "
                        + (ok ? "palindrome" : "not a palindrome"));
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void compare() {
        String input = PerformanceBenchmark.palindromeOfLength(2000);
        System.out.println("Timing each strategy on a 2000-character palindrome (average per check):");
        for (PerformanceBenchmark.Result r : PerformanceBenchmark.run(input, 300, 1000)) {
            System.out.printf("  %-15s %8d ns%n", r.name(), r.averageNanos());
        }
        System.out.println("(Numbers differ by machine and run; compare the order, not the exact values.)");
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return null;
        return in.nextLine().trim();
    }
}
