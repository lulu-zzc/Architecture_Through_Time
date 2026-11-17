package archmap.com.architecturemap.service;

public interface MailerService {
    void sendSignupCode(String toEmail, String code);

    void sendEmailChangeCode(String toEmail, String code);

    void sendEmailChangedNotice(String oldEmail);

    void sendEmailLoginCode(String toEmail, String code);

    void sendPasswordChangeCode(String toEmail, String code);
}
