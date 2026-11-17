package archmap.com.architecturemap.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class VerificationCode {
    private final SecureRandom random = new SecureRandom();
    private final SecretKeySpec key;

    public VerificationCode(@Value("${app.signup.code-hmac-key}") String base64Key) {
        byte[] bytes = Base64.getDecoder().decode(base64Key);
        if (bytes.length < 32) throw new IllegalArgumentException("HMAC key too short");
        this.key = new SecretKeySpec(bytes, "HmacSHA256");
    }

    public String generate() {
        StringBuilder code = new StringBuilder(8);
        for (int i = 0; i < 8; i++) code.append(random.nextInt(10));
        return code.toString();
    }

    public String mac(String purpose, String challengeId, String code) {
        if (!"signup".equals(purpose)
                && !"email-change".equals(purpose)
                && !"email-login".equals(purpose)
                && !"password-change".equals(purpose)
        )
            throw new IllegalArgumentException("Unsupported code purpose");
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(key);
            byte[] result = hmac.doFinal((purpose + ":" + challengeId + ":" + code).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(result);
        } catch (Exception e) {
            throw new IllegalStateException("Could not calculate code MAC", e);
        }
    }

    public boolean matches(String purpose, String challengeId, String code, String storedMac) {
        if (code == null || !code.matches("[0-9]{8}") || storedMac == null) return false;
        return MessageDigest.isEqual(mac(purpose, challengeId, code).getBytes(StandardCharsets.US_ASCII), storedMac.getBytes(StandardCharsets.US_ASCII));
    }
}
