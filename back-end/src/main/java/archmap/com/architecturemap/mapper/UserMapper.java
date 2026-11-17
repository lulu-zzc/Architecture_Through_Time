package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.User;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {
    void insert(User user);

    @Delete("delete from user where id=#{id}")
    void delete(Integer id);

    @Update("update user set username=#{username}, bio=#{bio}, country=#{country}, city=#{city}, update_time=#{updateTime} where id=#{id}")
    void update(User user);

    @Update("update user set avatar=#{avatar}, update_time=#{updateTime} where id=#{id}")
    void updateAvatar(User user);

    @Select("select password from user where id = #{id}")
    String selectPasswordById(Integer id);

    @Update("update user set password=#{password}, update_time=#{updateTime} where id=#{id}")
    void updatePassword(@Param("id") Integer id, @Param("password") String password, @Param("updateTime") LocalDateTime updateTime);

    @Update("update user set email = #{newEmail}, email_verified_time = NOW(6), update_time = #{updateTime} where id = #{id} and email = #{oldEmail}")
    int updateEmail(@Param("id") Integer id, @Param("oldEmail") String oldEmail, @Param("newEmail") String newEmail, @Param("updateTime") LocalDateTime updateTime);

    @Select("select id, username, avatar, bio, country, city from user where id=#{id}")
    User searchById(Integer id);

    @Select("select username from user where id=#{id}")
    String haveUser(Integer id);

    @Select("select id, username, avatar, password from user where email=#{email}")
    User selectByEmail(User user);

    @Select("select id from user where email=#{email}")
    Integer haveUserByEmail(String email);

    @Select("select id from user where username=#{username}")
    Integer haveUserByUsername(String username);

    @Select("select id, username, email, create_time, update_time, avatar, bio, country, city from user where id=#{id}")
    User selectSelfById(Integer id);

    @Select("select id, email from user where email = #{email} and email_verified_time is not null")
    User selectVerifiedByEmail(String email);

    @Select("select id, email, username, avatar from user where id = #{id} and email_verified_time is not null ")
    User selectVerifiedForCodeLoginById(Integer id);

    @Select("select id, email from user where id = #{id} and email_verified_time is not null")
    User selectVerifiedPasswordEmailById(Integer userId);

    @Select("select id, email from user where id = #{id} and email_verified_time is not null for update")
    User selectVerifiedPasswordEmailForUpdate(Integer userId);

    List<User> searchByIds(List<Integer> ids);
}
