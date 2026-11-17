package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.SavedArchitecture;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SavedArchitectureMapper {
    @Insert("insert into savedArchitecture (id_arch, id_user, save_time) values (#{idArch}, #{idUser}, #{saveTime})")
    void insert(SavedArchitecture savedArchitecture);

    @Delete("delete from savedArchitecture where id=#{id} and id_user=#{idUser}")
    void delete(Integer id, Integer idUser);

    @Delete("delete from savedArchitecture where id_user=#{idUser}")
    void deleteWhenDeletingUser(Integer idUser);

    List<SavedArchitecture> searchByUser(Integer idUser);

    @Select("select id from savedArchitecture where id_arch = #{idArch} and id_user = #{idUser} limit 1")
    Integer haveSavedArch(Integer idArch, Integer idUser);
}
