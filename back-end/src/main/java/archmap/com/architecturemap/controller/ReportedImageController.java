package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.ReportedImage;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.ReportedImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/report")
public class ReportedImageController {
    @Autowired
    private ReportedImageService reportedImageService;

    @PostMapping
    public Result report(@RequestBody ReportedImage reportedImage){
        reportedImageService.report(reportedImage);
        log.info("Image report submitted: galleryId={}", reportedImage.getIdGallery());
        return Result.success();
    }
}
