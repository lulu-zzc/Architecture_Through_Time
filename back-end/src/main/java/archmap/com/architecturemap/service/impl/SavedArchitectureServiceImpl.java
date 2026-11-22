package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.SavedArchitectureMapper;
import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.SavedArchitecture;
import archmap.com.architecturemap.service.SavedArchitectureService;
import archmap.com.architecturemap.vo.SavedArchitectureSearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SavedArchitectureServiceImpl implements SavedArchitectureService {
    @Autowired
    private SavedArchitectureMapper savedArchitectureMapper;
    private Integer pageSize=12; //12

    @Override
    public void insert(SavedArchitecture savedArchitecture) {
        savedArchitecture.setSaveTime(LocalDateTime.now());
        savedArchitectureMapper.insert(savedArchitecture);
    }

    @Override
    public void delete(Integer id, Integer idUser) {
        savedArchitectureMapper.delete(id,idUser);
    }

    @Override
    public SavedArchitectureSearchByUserVO searchByUser(Integer page, Integer idUser) {
        PageHelper.startPage(page, pageSize);
        List<SavedArchitecture> list=savedArchitectureMapper.searchByUser(idUser);
        Page<SavedArchitecture> p=(Page<SavedArchitecture>) list;
        return new SavedArchitectureSearchByUserVO(p.getPages(),p.getTotal(),p.getResult());
    }

    @Override
    public Integer haveSavedArch(Integer idArch, Integer idUser) {
        return savedArchitectureMapper.haveSavedArch(idArch, idUser);
    }

    @Override
    public void deleteAll(Integer idUser) {
        savedArchitectureMapper.deleteWhenDeletingUser(idUser);
    }
}