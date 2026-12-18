/** One way of checking whether text is a palindrome (UC12: Strategy pattern). */
public interface PalindromeStrategy {

    /** Short display name, e.g. "Two pointer". */
    String name();

    /** Checks already-normalized text (lower case letters and digits only). */
    boolean check(String text);
}
