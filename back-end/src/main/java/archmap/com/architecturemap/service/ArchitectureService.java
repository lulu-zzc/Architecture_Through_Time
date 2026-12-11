package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.vo.ArchitectureSearchByUserVO;

import java.util.List;

public interface ArchitectureService {

    List<Architecture> searchAll(Integer startYear, Integer endYear, List<Integer> style);

    List<Architecture> searchByName(String name);

    Architecture searchById(Integer id);

    List<Architecture> searchByIds(List<Integer> ids);

    Architecture searchDetailById(Integer id);

    Architecture searchRandom();

    ArchitectureSearchByUserVO searchAllByUser(Integer uploaderId, Integer page);

    List<Architecture> searchSuggestions();
}
