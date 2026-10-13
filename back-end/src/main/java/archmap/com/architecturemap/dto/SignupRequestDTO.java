package archmap.com.architecturemap.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequestDTO {
    private String username;
    private String password;
    private String email;
    private String bio;
    private Integer country;
    private String city;
}
