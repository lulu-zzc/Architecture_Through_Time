package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PendingEmailLogin {
    private String challengeId;
    private String email;
    private Integer userId;
    private String codeMac;
    private LocalDateTime expiresTime;
    private LocalDateTime resendAfter;
    private Integer attempts;
    private LocalDateTime createdTime;
}
