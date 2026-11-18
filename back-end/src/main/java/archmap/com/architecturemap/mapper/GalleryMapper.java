package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Gallery;
import org.apache.ibatis.annotations.Delete;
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

    @Update("""
    UPDATE gallery g
    JOIN (SELECT id_gallery, COUNT(*) AS likes_to_remove FROM likedImage WHERE id_user = #{idUser} GROUP BY id_gallery) user_likes ON user_likes.id_gallery = g.id
    SET g.likes = GREATEST(COALESCE(g.likes, 0) - user_likes.likes_to_remove,0)
    """)
    void updateWhenDeletingUser(Integer idUser);

    @Update("update gallery set image='https://icons.veryicon.com/png/o/miscellaneous/regular-icon/ban-13.png', likes=0 where state=0")
    void changeBannedImage(String url);

    @Select("select id, id_arch, image, uploader_id from gallery where id = #{idGallery} for update")
    Gallery lockForDelete(Integer idGallery);

    @Delete("delete from gallery where id = #{idGallery} and uploader_id = #{idUser}")
    int deleteOwned(Integer idGallery, Integer idUser);

    @Select("select image from gallery where id_arch = #{idArch} and state = 1 order by likes desc, id limit 1")
    String findNextMainImage(Integer idArch);

    @Select("select id from gallery where uploader_id = #{idUser} order by id")
    List<Integer> findIdsByUploader(Integer idUser);
}
