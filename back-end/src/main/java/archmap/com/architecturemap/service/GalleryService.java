package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.vo.GallerySearchByUserVO;

import java.util.List;

public interface GalleryService {
    void insert(Gallery gallery);

    GallerySearchByUserVO searchByUser(Integer idUser, Integer page);

    void updateAllMainImages();

    boolean delete(Integer idGallery, Integer idUser);

    List<Integer> deleteGalleryByUser(Integer idUser);
}
