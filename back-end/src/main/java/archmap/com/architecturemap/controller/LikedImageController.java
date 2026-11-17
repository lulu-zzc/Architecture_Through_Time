package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.LikedImageService;
import archmap.com.architecturemap.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/likedImage")
public class LikedImageController {
    @Autowired
    private LikedImageService likedImageService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @PostMapping("/{idGallery}")
    public Result likeImage(@RequestHeader(value = "token", required = false) String token, @PathVariable Integer idGallery) {
        Integer idUser = currentUserId(token);
        log.info("User {} liked image id {}", idUser, idGallery);
        likedImageService.likeImage(idGallery, idUser);
        return Result.success();
    }

    @DeleteMapping("/{idGallery}")
    public Result dislikeImage(@RequestHeader(value = "token", required = false) String token, @PathVariable Integer idGallery) {
        Integer idUser = currentUserId(token);
        log.info("User {} canceled liking on image id {}", idUser, idGallery);
        likedImageService.dislikeImage(idGallery, idUser);
        return Result.success();
    }

    @GetMapping
    public Result searchByUser(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer page) {
        Integer idUser = currentUserId(token);
        log.info("search likedImage by User: idUser={}, page={}", idUser, page);
        return Result.success(likedImageService.searchByUser(idUser, page));
    }

    @DeleteMapping("/all")
    public Result deleteAll(@RequestHeader(value = "token", required = false) String token) {
        Integer idUser = currentUserId(token);
        log.info("User {} cleared all liked images", idUser);
        likedImageService.deleteAll(idUser);
        return Result.success();
    }
}
