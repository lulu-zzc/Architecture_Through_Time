package archmap.com.architecturemap.vo;

import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.Gallery;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GallerySearchByUserVO {
    private Integer totPage;
    private Long totImage;
    private List<Gallery> galleries;
}
