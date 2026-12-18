/** UC11: the one class callers use. It normalizes the text, then delegates to a strategy. */
public final class PalindromeService {

    private PalindromeStrategy strategy;

    public PalindromeService(PalindromeStrategy strategy) {
        setStrategy(strategy);
    }

    public void setStrategy(PalindromeStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("A strategy is required.");
        this.strategy = strategy;
    }

    public PalindromeStrategy getStrategy() {
        return strategy;
    }

    /**
     * Returns true if the text reads the same both ways, ignoring case, spaces and punctuation.
     * Null text, or text with no letters or digits at all, is not a palindrome.
     *
     * @throws IllegalArgumentException if the text is too long for the recursive strategy
     */
    public boolean isPalindrome(String text) {
        if (text == null) return false;
        String normalized = TextNormalizer.normalize(text);
        if (normalized.isEmpty()) return false;
        try {
            return strategy.check(normalized);
        } catch (StackOverflowError e) {
            throw new IllegalArgumentException(
                    "Text is too long for the " + strategy.name() + " strategy.");
        }
    }
}
