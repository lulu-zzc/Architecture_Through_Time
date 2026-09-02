package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.SavedArchitecture;
import archmap.com.architecturemap.service.SavedArchitectureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/savedArchitecture")
public class SavedArchitectureController {
    @Autowired
    private SavedArchitectureService savedArchitectureService;

    @PostMapping
    public Result insert(@RequestBody SavedArchitecture savedArchitecture){
        log.info("insert savedArchitecture: {}", savedArchitecture);
        savedArchitectureService.insert(savedArchitecture);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(Integer id, Integer idUser){
        log.info("delete savedArchitecture: id={}, idUser={}", id,idUser);
        savedArchitectureService.delete(id,idUser);
        return Result.success();
    }

    @GetMapping
    public Result searchByUser(Integer page, Integer idUser){
        log.info("search SavedArchitecture by user: page={}, idUser={}",page, idUser);
        return Result.success(savedArchitectureService.searchByUser(page, idUser));
    }


}
