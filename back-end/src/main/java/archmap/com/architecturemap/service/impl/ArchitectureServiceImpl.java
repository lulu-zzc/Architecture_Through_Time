package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.*;
import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.service.ArchitectureService;
import archmap.com.architecturemap.vo.ArchitectureSearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class ArchitectureServiceImpl implements ArchitectureService {
    @Autowired
    private ArchitectureMapper architectureMapper;
    @Autowired
    private InfluenceMapper influenceMapper;
    @Autowired
    private HistoricalContextMapper historicalContextMapper;
    @Autowired
    private GalleryMapper galleryMapper;
    @Autowired
    private AchievementMapper achievementMapper;
    @Autowired
    private RelationMapper relationMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CommentMapper commentMapper;

    @Override
    public List<Architecture> searchAll(Integer startYear, Integer endYear, List<Integer> style) {
        return architectureMapper.searchAll(startYear,endYear, style);
    }

    @Override
    public List<Architecture> searchByName(String name) {
        return architectureMapper.searchByName(name);
    }

    @Override
    public Architecture searchById(Integer id) {
        return architectureMapper.searchById(id);
    }

    @Override
    public List<Architecture> searchByIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return architectureMapper.searchByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public Architecture searchDetailById(Integer id) {
        Architecture a=architectureMapper.searchDetailById(id);
        a.setInfluenceList(influenceMapper.searchById(id));
        a.setHistoricalContextList(historicalContextMapper.searchById(id));
        a.setGalleryList(galleryMapper.searchByArch(id));
        a.setAchievementList(achievementMapper.searchById(id));

        List<Integer> RelatedByStyleIds= relationMapper.searchByIdAndCategory(id,"style");
        a.setRelatedByStyle(searchByIds(RelatedByStyleIds));
        List<Integer> RelatedByYearIds= relationMapper.searchByIdAndCategory(id,"historical period");
        a.setRelatedByYear(searchByIds(RelatedByYearIds));
        List<Integer> RelatedByLocationIds= relationMapper.searchByIdAndCategory(id,"location");
        a.setRelatedByLocation(searchByIds(RelatedByLocationIds));
        List<Integer> RelatedByFeatureIds= relationMapper.searchByIdAndCategory(id,"architectural features");
        a.setRelatedByFeature(searchByIds(RelatedByFeatureIds));

        a.setCommentList(commentMapper.searchByArch(a.getId()));

        if(a.getUploaderId()!=null&&userMapper.haveUser(a.getUploaderId())!=null){
            a.setUploader(userMapper.searchById(a.getUploaderId()));
        }
        return a;
    }

    @Override
    public Architecture searchRandom() {
        Integer tot=architectureMapper.getTotal();
        Random random = new Random();
        int num = random.nextInt(tot) + 1;
        log.info("get Architecture id="+num);
        return searchDetailById(num);
    }

    @Override
    public ArchitectureSearchByUserVO  searchAllByUser(Integer uploaderId, Integer page) {
        PageHelper.startPage(page, 6);
        List<Architecture> list = architectureMapper.searchAllByUser(uploaderId);
        Page<Architecture> result = (Page<Architecture>) list;
        return new ArchitectureSearchByUserVO(result.getPages(), result.getTotal(), result.getResult());
    }

    @Override
    public List<Architecture> searchSuggestions() {
        return architectureMapper.searchSuggestions();
    }
}
