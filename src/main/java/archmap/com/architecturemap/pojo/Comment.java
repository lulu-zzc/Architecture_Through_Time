package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {
    private Integer id;
    private Integer idArch;
    private Integer idUser;
    private String comment;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    private User user;
    private Architecture architecture;
}
