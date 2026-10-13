package archmap.com.architecturemap.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdatePasswordVO {
    private String currentPassword;
    private String newPassword;
}
