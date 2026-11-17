package archmap.com.architecturemap.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PendingOssDeleteMapper {
    @Insert("insert into pendingOssDelete (id_gallery, image_url, created_time) values (#{idGallery}, #{imageUrl}, #{createdTime})")
    int insert(Integer idGallery, String imageUrl, LocalDateTime createdTime);

    @Select("select image_url from pendingOssDelete where id_gallery = #{idGallery}")
    String findImageUrl(Integer idGallery);

    @Select("select id_gallery from pendingOssDelete order by created_time limit 50")
    List<Integer> findPendingIds();

    @Delete("delete from pendingOssDelete where id_gallery = #{idGallery}")
    int deleteJob(Integer idGallery);

    @Select("""
        select
            (select count(*) from gallery
             where image = #{imageUrl})
          + (select count(*) from detail
             where main_image = #{imageUrl})
          + (select count(*) from influence
             where image = #{imageUrl})
          + (select count(*) from temporaryArchitecture
             where image = #{imageUrl})
          + (select count(*) from user
             where avatar = #{imageUrl})
        """)
    long countOtherReferences(String imageUrl);
}
