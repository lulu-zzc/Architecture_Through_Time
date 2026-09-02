package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.ReportedImage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReportedImageMapper {
    void report(ReportedImage reportedImage);
}
