package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Achievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AchievementMapper {
    @Select("select id, achievement from achievement where id_arch=#{id}")
    List<Achievement> searchById(Integer id);
}
