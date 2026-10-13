package archmap.com.architecturemap.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginInfoVO {
    private Integer id;
    private String username;
    private String avatar;
    private String token;

    private Boolean valid;
}
