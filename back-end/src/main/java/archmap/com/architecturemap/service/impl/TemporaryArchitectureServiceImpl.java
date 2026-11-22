package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.ArchitectureMapper;
import archmap.com.architecturemap.mapper.TemporaryArchitectureMapper;
import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.InsertArchStatus;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import archmap.com.architecturemap.service.TemporaryArchitectureService;
import archmap.com.architecturemap.vo.CommentSearchByUserVO;
import archmap.com.architecturemap.vo.TemporaryArchitectureSearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TemporaryArchitectureServiceImpl implements TemporaryArchitectureService {
    @Autowired
    private TemporaryArchitectureMapper temporaryArchitectureMapper;
    @Autowired
    private ArchitectureMapper architectureMapper;
    private Integer pageSize=12; //15

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public InsertArchStatus insert(TemporaryArchitecture temporaryArchitecture) {
        if(architectureMapper.haveArchitecture(temporaryArchitecture.getName())!=null) return InsertArchStatus.EXISTS;
        if(temporaryArchitectureMapper.haveArchitecture(temporaryArchitecture.getName())!=null) return InsertArchStatus.PENDING;
        temporaryArchitecture.setCreateTime(LocalDateTime.now());
        temporaryArchitectureMapper.insert(temporaryArchitecture);
        return InsertArchStatus.SUCCESS;
    }

    @Override
    @Transactional(readOnly = true)
    public TemporaryArchitectureSearchByUserVO searchByUser(Integer idUser, Integer page) {
        PageHelper.startPage(page, pageSize);
        List<TemporaryArchitecture> list=temporaryArchitectureMapper.searchByUser(idUser);
        Page<TemporaryArchitecture> result = (Page<TemporaryArchitecture>) list;

        List<Integer> approvedIds = list.stream()
                .filter(item -> Integer.valueOf(1).equals(item.getState()))
                .map(TemporaryArchitecture::getIdArch)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (!approvedIds.isEmpty()) {
            List<Architecture> approved = architectureMapper.searchByIdsAndUploader(approvedIds, idUser);
            Map<Integer, Architecture> architectureById = new HashMap<>();
            for (Architecture architecture : approved)
                architectureById.put(architecture.getId(), architecture);

            for (TemporaryArchitecture item : list) {
                if (Integer.valueOf(1).equals(item.getState()))
                    item.setArchitecture(architectureById.get(item.getIdArch()));
            }
        }

        return new TemporaryArchitectureSearchByUserVO(result.getPages(), result.getTotal(), result.getResult());
    }
}
