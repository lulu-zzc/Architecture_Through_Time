package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {
    void insert(User user);

    @Delete("delete from user where id=#{id}")
    void delete(Integer id);

    @Update("update user set username=#{username}, bio=#{bio}, country=#{country}, city=#{city}, update_time=#{updateTime} where id=#{id}")
    void update(User user);

    @Update("update user set avatar=#{avatar}, update_time=#{updateTime} where id=#{id}")
    void updateAvatar(User user);

    @Update("update user set password=#{password}, update_time=#{updateTime} where id=#{id}")
    void updatePassword(User user);

    @Update("update user set email=#{email}, update_time=#{updateTime} where id=#{id}")
    void updateEmail(User user);

    @Select("select id, username, email, create_time, update_time, avatar, bio, country, city from user where id=#{id}")
    User searchById(Integer id);

    @Select("select username from user where id=#{id}")
    String haveUser(Integer id);

    @Select("select id, username, avatar from user where email=#{email} and password=#{password}")
    User selectByEmailAndPassword(User user);

    @Select("select id from user where email=#{email}")
    Integer haveUserByEmail(String email);

    @Select("select id from user where username=#{username}")
    Integer haveUserByUsername(String username);
}
