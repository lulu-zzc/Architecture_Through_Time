package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemporaryArchitecture {
    private Integer id;
    private Integer idUser;
    private String name;
    private String location;
    private String image;
    private String comment;
    private LocalDateTime createTime;
    private Integer state;
    private Integer idArch;

    private Architecture architecture;
}
