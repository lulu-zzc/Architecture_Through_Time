package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.GalleryService;
import archmap.com.architecturemap.service.PendingOssDeleteService;
import archmap.com.architecturemap.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/gallery")
public class GalleryController {
    @Autowired
    private GalleryService galleryService;
    @Autowired
    private PendingOssDeleteService pendingOssDeleteService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @PostMapping
    public Result insert(@RequestBody Gallery gallery){
        log.info("insert gallery image: {}", gallery);
        galleryService.insert(gallery);
        return Result.success();
    }

    @GetMapping
    public Result searchByUser(Integer idUser, Integer page){
        log.info("search gallery by user: idUser={}, page={}", idUser, page);
        return Result.success(galleryService.searchByUser(idUser, page));
    }

    @DeleteMapping("/{idGallery}")
    public Result delete(@RequestHeader(value = "token", required = false) String token, @PathVariable Integer idGallery) {
        final Integer idUser=currentUserId(token);
        boolean hasOssDeleteJob = galleryService.delete(idGallery, idUser);
        boolean ossDeletionPending = hasOssDeleteJob && !pendingOssDeleteService.tryDelete(idGallery);
        return Result.success(Map.of("ossDeletionPending", ossDeletionPending));
    }


}
