package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Country;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CountryMapper {
    @Select("select id, name from country")
    List<Country> searchAll();
}
