package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.SavedArchitecture;
import archmap.com.architecturemap.vo.SavedArchitectureSearchByUserVO;

public interface SavedArchitectureService {
    void insert(SavedArchitecture savedArchitecture);

    void delete(Integer id, Integer idUser);

    SavedArchitectureSearchByUserVO searchByUser(Integer page, Integer idUser);
}
