package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.ArchitectureMapper;
import archmap.com.architecturemap.mapper.GalleryMapper;
import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.service.GalleryService;
import archmap.com.architecturemap.vo.CommentSearchByUserVO;
import archmap.com.architecturemap.vo.GallerySearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GalleryServiceImpl implements GalleryService {
    @Autowired
    private GalleryMapper galleryMapper;
    @Autowired
    private ArchitectureMapper architectureMapper;

    private Integer pageSize=15; //15
    private String banPhoto="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/2026/07/c05c1014-5379-4c6c-b8ba-81d0ad4454eb.png";

    @Override
    public void insert(Gallery gallery) {
        gallery.setUploadTime(LocalDateTime.now());
        galleryMapper.insert(gallery);
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public GallerySearchByUserVO searchByUser(Integer idUser, Integer page) {
        galleryMapper.changeBannedImage(banPhoto);
        PageHelper.startPage(page, pageSize);
        List<Gallery> list=galleryMapper.searchByUser(idUser);
        Page<Gallery> p=(Page<Gallery>) list;
        return new GallerySearchByUserVO(p.getPages(),p.getTotal(),p.getResult());
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void updateAllMainImages() {
        List<Integer> ids=architectureMapper.getAllIds();
        ids.forEach(idArch->{
            String image=galleryMapper.getImageOfMostLikes(idArch);
            if(image!=null) architectureMapper.updateMainImage(image, idArch);
        });
    }
}
