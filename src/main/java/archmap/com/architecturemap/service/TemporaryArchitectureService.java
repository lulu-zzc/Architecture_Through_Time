package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.InsertArchStatus;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import archmap.com.architecturemap.vo.TemporaryArchitectureSearchByUserVO;

public interface TemporaryArchitectureService {
    InsertArchStatus insert(TemporaryArchitecture temporaryArchitecture);

    TemporaryArchitectureSearchByUserVO searchByUser(Integer idUser, Integer page);
}
