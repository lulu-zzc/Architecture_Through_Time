package archmap.com.architecturemap.service;

import archmap.com.architecturemap.vo.GallerySearchByUserVO;

public interface LikedImageService {
    void likeImage(Integer idGallery, Integer idUser);

    void dislikeImage(Integer idGallery, Integer idUser);

    GallerySearchByUserVO searchByUser(Integer idUser, Integer page);

    void deleteAll(Integer idUser);
}
