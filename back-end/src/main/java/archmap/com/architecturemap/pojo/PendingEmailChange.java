package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PendingEmailChange {
    private String challengeId;
    private Integer userId;
    private String oldEmail;
    private String newEmail;
    private String codeMac;
    private LocalDateTime expiresTime;
    private LocalDateTime resendAfter;
    private Integer attempts;
    private LocalDateTime createdTime;
}
