package archmap.com.architecturemap.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPasswordCodeRequestDTO {
    private String challengeId;
    private String code;
    private String newPassword;
}
