package archmap.com.architecturemap.task;

import archmap.com.architecturemap.mapper.GalleryMapper;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.GalleryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GalleryTask {
    @Autowired
    private GalleryService galleryService;

    //@Scheduled(cron = "*/10 * * * * ?")
    @Scheduled(cron = "0 0 2 * * ?")
    public Result updateMainImages() {
        log.info("update main image");
        galleryService.updateAllMainImages();
        return Result.success();
    }
}

