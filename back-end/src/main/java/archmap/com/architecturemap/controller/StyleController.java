package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.StyleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/style")
public class StyleController {
    @Autowired
    private StyleService styleService;

    @GetMapping
    public Result searchAll(){
        log.info("search all styles");
        return Result.success(styleService.searchAll());
    }
}
