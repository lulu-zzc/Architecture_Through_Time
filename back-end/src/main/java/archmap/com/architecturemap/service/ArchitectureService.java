package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.Architecture;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ArchitectureService {

    List<Architecture> searchAll(Integer startYear, Integer endYear, List<Integer> style);

    List<Architecture> searchByName(String name);

    Architecture searchById(Integer id);

    List<Architecture> searchByIds(List<Integer> ids);

    Architecture searchDetailById(Integer id);

    Architecture searchRandom();
}
