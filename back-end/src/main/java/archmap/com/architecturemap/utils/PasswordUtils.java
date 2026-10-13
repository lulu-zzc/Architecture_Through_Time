package archmap.com.architecturemap.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PasswordUtils {
    private static final BCryptPasswordEncoder ENCODER =
            new BCryptPasswordEncoder();

    private PasswordUtils() {}

    public static String hash(String password) {
        return ENCODER.encode(password);
    }

    public static boolean isLegacyPlaintext(String stored) {
        return stored != null && !stored.matches(
                "^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    }

    public static boolean matches(String input, String stored) {
        if (input == null || stored == null) {
            return false;
        }

        if (!isLegacyPlaintext(stored)) {
            return ENCODER.matches(input, stored);
        }

        return MessageDigest.isEqual(
                input.getBytes(StandardCharsets.UTF_8),
                stored.getBytes(StandardCharsets.UTF_8));
    }
}
