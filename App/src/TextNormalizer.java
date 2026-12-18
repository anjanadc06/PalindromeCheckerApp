import java.util.Locale;

/** UC10: makes "A man, a plan, a canal: Panama" comparable by ignoring case, spaces and punctuation. */
public final class TextNormalizer {

    private TextNormalizer() { }

    /** Lower-cases the text and keeps only letters and digits. */
    public static String normalize(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toLowerCase(Locale.ROOT).toCharArray()) {
            if (Character.isLetterOrDigit(c)) sb.append(c);
        }
        return sb.toString();
    }
}
