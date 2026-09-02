package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper {
    @Insert("insert into comment (id_arch, id_user, comment, create_time, update_time) values (#{idArch}, #{idUser}, #{comment},#{createTime}, #{updateTime})")
    void insert(Comment comment);

    @Delete("delete from comment where id=#{id} and id_user=#{idUser}")
    void delete(Integer idUser, Integer id);

    List<Comment> searchByUser(Integer idUser);

    List<Comment> searchByArch(Integer idArch);

    @Delete("delete from comment where id_user=#{idUser}")
    void deleteWhenDeletingUser(Integer idUser);

}
