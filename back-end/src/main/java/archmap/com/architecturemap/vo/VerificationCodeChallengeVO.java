package archmap.com.architecturemap.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerificationCodeChallengeVO {
    private String challengeId;
    private int expiresInSeconds;
    private int resendAfterSeconds;
}
