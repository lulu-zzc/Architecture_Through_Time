package archmap.com.architecturemap.utils;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

public final class PasswordPolicy {
    private static final int MIN_CHARS = 15;
    private static final int MAX_BYTES = 72; // bcrypt 的输入上限

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private static final Set<String> BLOCKED = Set.of(
            "123456789012345",
            "111111111111111",
            "aaaaaaaaaaaaaaa",
            "passwordpassword",
            "password123456789",
            "qwertyuiopasdfg",
            "adminadminadmin",
            "iloveyouiloveyou"
    );

    private PasswordPolicy() {}

    public static void validate(String password) {
        if (password == null || password.isBlank())
            throw badRequest("Password is required");

        int characters = password.codePointCount(0, password.length());
        if (characters < MIN_CHARS)
            throw badRequest("Password must contain at least 15 characters");

        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES)
            throw badRequest("Password is too long for bcrypt");

        String normalized = password.strip().toLowerCase(Locale.ROOT);
        if (BLOCKED.contains(normalized) || password.codePoints().distinct().count() == 1)
            throw badRequest("Password is too common or easy to guess");
    }


}
