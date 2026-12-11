package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.service.MailerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class MailerServiceImpl implements MailerService {
    private final JavaMailSender sender;
    private final ObjectMapper objectMapper;
    private final String provider;
    private final String brevoApiKey;
    private final String from;

    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public MailerServiceImpl(
            JavaMailSender sender,
            ObjectMapper objectMapper,
            @Value("${app.mail.provider}") String provider,
            @Value("${app.mail.brevo-api-key}") String brevoApiKey,
            @Value("${app.mail.from}") String from
    ) {
        this.sender = sender;
        this.objectMapper = objectMapper;
        this.provider = provider;
        this.brevoApiKey = brevoApiKey;
        this.from = from;
    }

    private void sendCode(String toEmail, String code, String subject, String heading, String explanation, String ignoredText) {
        if (code == null || !code.matches("[0-9]{8}"))
            throw new IllegalArgumentException("Invalid email verification code");
        String plain = "Architecture Through Time\n\n" + heading + "\n"
                + explanation + "\n\nYour verification code: " + code + "\n"
                + "This code expires in 10 minutes.\n" + ignoredText;
        String html = codeHtml(heading, explanation, ignoredText, code);
        sendMime(toEmail, subject, plain, html);
    }

    private String codeHtml(String heading, String explanation, String ignoredText, String code) {
        return """
            <!doctype html>
            <html lang="en">
            <body style="margin:0;padding:32px 16px;background:#f5f3ef;"
                  bgcolor="#f5f3ef">
              <table role="presentation" cellpadding="0" cellspacing="0"
                     border="0" style="width:100%;max-width:560px;
                     margin:0 auto;background:#ffffff;" bgcolor="#ffffff">
                <tr><td style="padding:36px 36px 12px;">
                  <p style="margin:0;color:#8a6444;font:700 14px Arial,sans-serif;
                            letter-spacing:2px;">ARCHITECTURE THROUGH TIME</p>
                </td></tr>
                <tr><td style="padding:12px 36px 32px;">
                  <h1 style="margin:0 0 16px;color:#26221f;
                             font:700 27px Arial,sans-serif;">{{HEADING}}</h1>
                  <p style="margin:0 0 24px;color:#55504b;
                            font:16px/1.6 Arial,sans-serif;">{{EXPLANATION}}</p>
                  <p style="margin:0 0 24px;padding:18px;background:#f5f3ef;
                            color:#26221f;text-align:center;
                            font:700 32px Arial,sans-serif;
                            letter-spacing:8px;">{{CODE}}</p>
                  <p style="margin:0;color:#55504b;font:14px/1.6 Arial,sans-serif;">
                    This code expires in 10 minutes. {{IGNORED_TEXT}}
                  </p>
                </td></tr>
              </table>
            </body>
            </html>
            """
                .replace("{{HEADING}}", heading)
                .replace("{{EXPLANATION}}", explanation)
                .replace("{{CODE}}", code)
                .replace("{{IGNORED_TEXT}}", ignoredText);
    }


    private void sendMime(String toEmail, String subject, String plain, String html) {
        if ("brevo".equalsIgnoreCase(provider)) {
            sendWithBrevo(toEmail, subject, html);
            return;
        }
        if (!"smtp".equalsIgnoreCase(provider)) throw new MailSendException("Unsupported mail provider");

        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from, "Architecture Through Time");
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(plain, html);
            sender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new MailPreparationException("Could not prepare email", e);
        }
    }

    private void sendWithBrevo(String toEmail, String subject, String html) {
        if (brevoApiKey == null || brevoApiKey.isBlank()) throw new MailSendException("Brevo API key is not configured");
        if (from == null || from.isBlank()) throw new MailSendException("Mail sender is not configured");
        try {
            Map<String, Object> payload = Map.of(
                    "sender", Map.of("name", "Architecture Through Time", "email", from),
                    "to", List.of(Map.of("email", toEmail)),
                    "subject", subject,
                    "htmlContent", html
            );

            String json = objectMapper.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                    .timeout(Duration.ofSeconds(20))
                    .header("accept", "application/json")
                    .header("content-type", "application/json")
                    .header("api-key", brevoApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300)
                throw new MailSendException("Brevo email request failed with HTTP status " + response.statusCode());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MailSendException("Email request was interrupted", e);
        } catch (IOException e) {
            throw new MailSendException("Could not send email through Brevo", e);
        }
    }

    @Override
    public void sendSignupCode(String toEmail, String code) {
        sendCode(toEmail, code,
                "Verify your Architecture Through Time email",
                "Verify your email",
                "Enter this code to finish creating your account.",
                "If you did not sign up, you can ignore this email.");
    }


    @Override
    public void sendEmailChangeCode(String toEmail, String code) {
        sendCode(toEmail, code,
                "Verify your new Architecture Through Time email",
                "Verify your new email",
                "Enter this code to finish changing your email address.",
                "If you did not request this change, you can ignore this email.");
    }

    @Override
    public void sendEmailChangedNotice(String oldEmail) {
        String plain = "Architecture Through Time\n\n"
                + "Your account email address was changed. "
                + "If this was not you, secure your account and contact us.";
        String html = """
            <!doctype html><html lang="en"><body
            style="margin:0;padding:32px 16px;background:#f5f3ef;">
            <table role="presentation" style="width:100%;max-width:560px;
            margin:0 auto;background:#ffffff;"><tr><td style="padding:36px;">
            <p style="color:#8a6444;font:700 14px Arial,sans-serif;">
            ARCHITECTURE THROUGH TIME</p>
            <h1 style="color:#26221f;font:700 27px Arial,sans-serif;">
            Your email address was changed</h1>
            <p style="color:#55504b;font:16px/1.6 Arial,sans-serif;">
            If this was not you, secure your account and contact us.</p>
            </td></tr></table></body></html>
            """;
        sendMime(oldEmail, "Your account email was changed", plain, html);
    }

    @Override
    public void sendEmailLoginCode(String toEmail, String code) {
        sendCode(toEmail, code,
                "Your Architecture Through Time login code",
                "Sign in to your account",
                "Enter this code to sign in to Architecture Through Time.",
                "If you did not request this code, you can ignore this email.");
    }

    @Override
    public void sendPasswordChangeCode(String toEmail, String code) {
        sendCode(toEmail, code,
                "Confirm your Architecture Through Time password change",
                "Change your password",
                "Enter this code to set a new password for your account.",
                "If you did not request this, secure your account and email.");
    }



}
