package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Gallery;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.GalleryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/gallery")
public class GalleryController {
    @Autowired
    private GalleryService galleryService;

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

}
