package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Style;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StyleMapper {
    @Select("select id, name, color, border_image, style_order from style order by style_order ")
    List<Style> searchAll();
}
