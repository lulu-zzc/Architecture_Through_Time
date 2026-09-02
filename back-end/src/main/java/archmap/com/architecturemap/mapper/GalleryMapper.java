package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Gallery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface GalleryMapper {
    List<Gallery> searchByArch(Integer id);

    void insert(Gallery gallery);

    @Update("update gallery set likes = likes+1 where id = #{id}")
    void likeImage(Integer id);

    @Update("update gallery set likes = likes-1 where id = #{id} and likes>0")
    void dislikeImage(Integer id);

    @Select("select g.id, g.id_arch, g.image, g.caption, g.likes, g.uploader_id, g.upload_time,g.source,g.state, a.name archName from gallery g left join architecture a on g.id_arch=a.id where g.uploader_id=#{idUser}")
    List<Gallery> searchByUser(Integer idUser);

    @Select("select image from gallery where id_arch=#{idArch} order by likes desc limit 1")
    String getImageOfMostLikes(Integer idArch);

    @Update("update gallery set likes=likes-1 where id in(select id_gallery from likedImage where id_user=#{idUser}) and likes>0")
    void updateWhenDeletingUser(Integer idUser);

    @Update("update gallery set image='https://icons.veryicon.com/png/o/miscellaneous/regular-icon/ban-13.png', likes=0 where state=0")
    void changeBannedImage(String url);
}
