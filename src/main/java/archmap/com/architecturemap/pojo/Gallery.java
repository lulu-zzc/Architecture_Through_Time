package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Gallery {
    private Integer id;
    private Integer idArch;
    private String image;
    private String caption;
    private Integer likes;
    private Integer uploaderId;
    private LocalDateTime uploadTime;
    private String source;
    private Integer state;

    private String archName;
    private LocalDateTime likeTime;

    private User uploader;
}
