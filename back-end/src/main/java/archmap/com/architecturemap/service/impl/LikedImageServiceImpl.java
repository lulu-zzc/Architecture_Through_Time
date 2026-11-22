package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.GalleryMapper;
import archmap.com.architecturemap.mapper.LikedImageMapper;
import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.service.LikedImageService;
import archmap.com.architecturemap.vo.GallerySearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LikedImageServiceImpl implements LikedImageService {
    @Autowired
    private LikedImageMapper likedImageMapper;
    @Autowired
    private GalleryMapper galleryMapper;
    private Integer pageSize=12; //12

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void likeImage(Integer idGallery, Integer idUser) {
        likedImageMapper.likeImage(idGallery, idUser, LocalDateTime.now());
        galleryMapper.likeImage(idGallery);
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void dislikeImage(Integer idGallery, Integer idUser) {
        Integer i=likedImageMapper.dislikeImage(idGallery, idUser);
        if(i>0) galleryMapper.dislikeImage(idGallery);
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public GallerySearchByUserVO searchByUser(Integer idUser, Integer page) {
        PageHelper.startPage(page, pageSize);
        List<Gallery> list=likedImageMapper.searchByUser(idUser);
        Page<Gallery> p=(Page<Gallery>) list;
        return new GallerySearchByUserVO(p.getPages(),p.getTotal(),p.getResult());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteAll(Integer idUser) {
        galleryMapper.updateWhenDeletingUser(idUser);
        likedImageMapper.deleteWhenDeletingUser(idUser);
    }
}
