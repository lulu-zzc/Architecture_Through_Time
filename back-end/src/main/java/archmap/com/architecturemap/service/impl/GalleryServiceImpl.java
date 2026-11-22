package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.*;
import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.service.GalleryService;
import archmap.com.architecturemap.utils.AliyunOSSOperator;
import archmap.com.architecturemap.vo.CommentSearchByUserVO;
import archmap.com.architecturemap.vo.GallerySearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GalleryServiceImpl implements GalleryService {
    @Autowired
    private GalleryMapper galleryMapper;
    @Autowired
    private ArchitectureMapper architectureMapper;
    @Autowired
    private LikedImageMapper likedImageMapper;
    @Autowired
    private ReportedImageMapper reportedImageMapper;
    @Autowired
    private PendingOssDeleteMapper pendingOssDeleteMapper;
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean delete(Integer idGallery, Integer idUser) {
        if (idGallery == null || idGallery <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid photo ID");
        Gallery photo = galleryMapper.lockForDelete(idGallery);
        if (photo == null)  throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Photo not found");
        if (!idUser.equals(photo.getUploaderId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own photo");
        likedImageMapper.deleteByGalleryId(idGallery);
        reportedImageMapper.deleteByGalleryId(idGallery);
        int deleted = galleryMapper.deleteOwned(idGallery, idUser);
        if (deleted != 1) throw new IllegalStateException("Could not delete gallery photo");

        // if this photo is the main image, change
        String nextImage = galleryMapper.findNextMainImage(photo.getIdArch());
        architectureMapper.replaceMainImageIfMatches(photo.getIdArch(), photo.getImage(), nextImage == null ? "" : nextImage);

        // OSS delete
        if (aliyunOSSOperator.isOwnUploadUrl(photo.getImage())) {
            pendingOssDeleteMapper.insert(idGallery, photo.getImage(), LocalDateTime.now());
            return true;
        }

        return false;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public List<Integer> deleteGalleryByUser(Integer idUser) {
        List<Integer> ids = galleryMapper.findIdsByUploader(idUser);
        for (Integer idGallery : ids) {
            delete(idGallery, idUser);
        }
        return ids;
    }
}
