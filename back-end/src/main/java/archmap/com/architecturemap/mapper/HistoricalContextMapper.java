package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.HistoricalContext;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HistoricalContextMapper {
    @Select("select id, historical_context, year from historicalContext where id_arch=#{id}")
    List<HistoricalContext> searchById(Integer id);
}
