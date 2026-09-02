package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Influence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface InfluenceMapper {
    @Select("select id, influence, image, description from influence where id_arch=#{id}")
    List<Influence> searchById(Integer id);
}
