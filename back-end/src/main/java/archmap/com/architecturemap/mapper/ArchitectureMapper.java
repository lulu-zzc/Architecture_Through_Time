package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.Architecture;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArchitectureMapper {
    List<Architecture> searchAll(Integer startYear, Integer endYear, List<Integer> style);

    List<Architecture> searchByName(String name);

    @Select("select arch.id, arch.name, arch.style, detail.location, detail.construction_period" +
            "            from architecture arch left join detail" +
            "            on arch.id=detail.id_arch" +
            "            where arch.id=#{id}")
    Architecture searchById(Integer id);

    List<Architecture> searchByIds(List<Integer> ids);

    @Select("select detail.id, detail.id_arch, detail.location, detail.summary,detail.height, detail.construction_period, detail.visitor_status, detail.preservation_status, detail.preservation_condition, detail.famous_for, detail.main_image, detail.uploader_id, \n" +
            "    a.id, a.name, a.year, a.style, a.longitude, a.latitude, a.id, a.name, a.year, a.style, a.longitude, a.latitude \n" +
            "    from architecture a left join detail on detail.id_arch=a.id where a.id=#{id}")
    Architecture searchDetailById(Integer id);

    @Select("select count(*) from architecture")
    Integer getTotal();

    @Select("select id from architecture where name=#{name}")
    Integer haveArchitecture(String name);

    @Select("select id from architecture")
    List<Integer> getAllIds();

    @Update("update detail set main_image=#{image} where id_arch = #{idArch}")
    void updateMainImage(String image, Integer idArch);

    @Update("update detail set main_image = #{newImage} where id_arch = #{idArch} and main_image = #{oldImage}")
    int replaceMainImageIfMatches(Integer idArch, String oldImage, String newImage);

    List<Architecture> searchAllByUser(Integer uploaderId);

    List<Architecture> searchByIdsAndUploader(@Param("ids") List<Integer> ids, @Param("uploaderId") Integer uploaderId);
}
