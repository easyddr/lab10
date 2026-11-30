import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ReflectionString {
    private static void change(String target, String replacement) throws Exception {
        if (target.length() != replacement.length())
            throw new IllegalArgumentException("Replacement must have the same length.");

        Field value = String.class.getDeclaredField("value");
        value.setAccessible(true);
        Object storage = value.get(target);

        if (storage instanceof char[] chars) {
            replacement.getChars(0, replacement.length(), chars, 0);
        } else if (storage instanceof byte[] bytes) {
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);
            byte coder = coderField.getByte(target);
            byte[] replacementBytes = coder == 0
                    ? replacement.getBytes(StandardCharsets.ISO_8859_1)
                    : replacement.getBytes(StandardCharsets.UTF_16BE);
            if (replacementBytes.length != bytes.length)
                throw new IllegalArgumentException("Replacement encoding/length is incompatible.");
            System.arraycopy(replacementBytes, 0, bytes, 0, bytes.length);
        } else {
            throw new IllegalStateException("Unsupported String.value type.");
        }
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            try {
                String literal = new String("HELLO".toCharArray());
                System.out.println("Literal before: " + literal);
                change(literal, "WORLD");
                System.out.println("Literal after:  " + literal);

                System.out.print("\\nEnter a string: ");
                String entered = new String(scanner.nextLine().toCharArray());
                System.out.println("Before change: " + entered);
                System.out.print("Replacement (same length): ");
                change(entered, scanner.nextLine());
                System.out.println("After change:  " + entered);
            } catch (Exception e) {
                System.out.println("Reflection error: " + e.getMessage());
            }
        }
    }
}