package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.ReportedImage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReportedImageMapper {
    void report(ReportedImage reportedImage);

    @Delete("delete from reportedImage where id_gallery = #{idGallery}")
    int deleteByGalleryId(Integer idGallery);
}
