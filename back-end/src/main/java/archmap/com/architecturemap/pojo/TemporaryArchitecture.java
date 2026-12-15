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
    private String city;
    private Integer country;
    private Integer time;
    private Integer style;
    private String image;
    private String comment;
    private LocalDateTime createTime;
    private Integer state;
    private Integer idArch;

    private Architecture architecture;
    private String recordKey;
}
