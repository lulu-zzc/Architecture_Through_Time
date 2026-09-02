package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavedArchitecture {
    private Integer id;
    private Integer idArch;
    private Integer idUser;
    private LocalDateTime saveTime;

    private Architecture architecture;
}
