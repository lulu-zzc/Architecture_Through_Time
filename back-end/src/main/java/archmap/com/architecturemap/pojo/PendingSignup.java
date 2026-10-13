package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PendingSignup {
    private String challengeId;
    private String email;
    private String username;
    private String passwordHash;
    private String bio;
    private Integer country;
    private String city;
    private String codeMac;
    private LocalDateTime expiresTime;
    private LocalDateTime resendAfter;
    private Integer attempts;
    private LocalDateTime createdTime;

}
