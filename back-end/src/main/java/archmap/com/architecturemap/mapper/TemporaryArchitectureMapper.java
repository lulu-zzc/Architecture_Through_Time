package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TemporaryArchitectureMapper {
    @Select("select id from temporaryArchitecture where name=#{name}")
    Integer haveArchitecture(String name);

    void insert(TemporaryArchitecture temporaryArchitecture);

    List<TemporaryArchitecture> searchByUser(Integer idUser);

    @Delete("delete from temporaryArchitecture where id_user=#{idUser}")
    Integer deleteWhenDeletingUser(Integer idUser);
}
