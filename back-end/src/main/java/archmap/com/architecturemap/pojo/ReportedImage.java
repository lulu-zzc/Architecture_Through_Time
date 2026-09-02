package archmap.com.architecturemap.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportedImage {
    private Integer id;
    private Integer idGallery;
    private LocalDateTime reportTime;
    private Integer reason;
    /*
    1. incorrect information
    2. not related to this building
    3. inappropriate content
    4. copyright violation
    5. low quality/ duplicate
     */
    private String note;
}
