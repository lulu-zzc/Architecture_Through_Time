package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Gallery;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface LikedImageMapper {
    @Insert("insert into likedImage (id_gallery, id_user, like_time) values (#{idGallery}, #{idUser}, #{likeTime})")
    void likeImage(Integer idGallery, Integer idUser, LocalDateTime likeTime);

    @Delete("delete from likedImage where id_gallery=#{idGallery} and id_user=#{idUser}")
    Integer dislikeImage(Integer idGallery, Integer idUser);

    @Select("select l.like_time, g.id, g.id_arch, g.image, g.caption, g.likes, g.uploader_id, g.upload_time, a.name archName\n" +
            "    from likedImage l left join gallery g on l.id_gallery=g.id\n" +
            "    left join architecture a on a.id=g.id_arch\n" +
            "    where l.id_user=#{idUser}")
    List<Gallery> searchByUser(Integer idUser);

    @Delete("delete from likedImage where id_user=#{idUser}")
    void deleteWhenDeletingUser(Integer idUser);

    @Delete("delete from likedImage where id_gallery = #{idGallery}")
    int deleteByGalleryId(Integer idGallery);

}
