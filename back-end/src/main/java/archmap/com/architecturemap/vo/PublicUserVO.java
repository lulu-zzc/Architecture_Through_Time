package archmap.com.architecturemap.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserVO {
    private Integer id;
    private String username;
    private String avatar;
    private String bio;
    private Integer country;
    private String city;
}
