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
import java.util.List;

@Service
public class TemporaryArchitectureServiceImpl implements TemporaryArchitectureService {
    @Autowired
    private TemporaryArchitectureMapper temporaryArchitectureMapper;
    @Autowired
    private ArchitectureMapper architectureMapper;
    private Integer pageSize=15; //15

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
    public TemporaryArchitectureSearchByUserVO searchByUser(Integer idUser, Integer page) {
        PageHelper.startPage(page, pageSize);
        List<TemporaryArchitecture> list=temporaryArchitectureMapper.searchByUser(idUser);
        Page<TemporaryArchitecture> p=(Page<TemporaryArchitecture>) list;
        return new TemporaryArchitectureSearchByUserVO(p.getPages(),p.getTotal(),p.getResult());
    }
}
