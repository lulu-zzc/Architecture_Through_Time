package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.LikedImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/likedImage")
public class LikedImageController {
    @Autowired
    private LikedImageService likedImageService;

    @PostMapping("/{idGallery}/{idUser}")
    public Result likeImage(@PathVariable Integer idGallery, @PathVariable Integer idUser){
        log.info("User {} liked image id {}", idUser, idGallery);
        likedImageService.likeImage(idGallery,idUser);
        return Result.success();
    }

    @DeleteMapping("/{idGallery}/{idUser}")
    public Result dislikeImage(@PathVariable Integer idGallery, @PathVariable Integer idUser){
        log.info("User {} canceled liking on image id {}", idUser, idGallery);
        likedImageService.dislikeImage(idGallery, idUser);
        return Result.success();
    }

    @GetMapping
    public Result searchByUser(Integer idUser, Integer page){
        log.info("search likedImage by User: idUser={}, page={}", idUser, page);
        return Result.success(likedImageService.searchByUser(idUser, page));
    }


}
