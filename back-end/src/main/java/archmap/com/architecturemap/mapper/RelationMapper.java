package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Architecture;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RelationMapper {
    @Select("select id_related from relation where id_arch=#{id} and category=#{category};")
    List<Integer> searchByIdAndCategory(Integer id, String category);
}
