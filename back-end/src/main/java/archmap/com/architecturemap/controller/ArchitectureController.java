package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Architecture;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.ArchitectureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/architecture")
public class ArchitectureController {
    @Autowired
    private ArchitectureService architectureService;

    @GetMapping
    public Result searchAll(Integer startYear, Integer endYear, @RequestParam List<Integer> style){
        log.info("search all the architectures for map: startYear={}, endYear={}, sytle={}",startYear, endYear,style);
        List<Architecture> list=architectureService.searchAll(startYear, endYear, style);
        return Result.success(list);
    }

    @GetMapping("/search")
    public Result searchByName(String name) {
        log.info("search architectures by name: {}",name);
        List<Architecture > list=architectureService.searchByName(name);
        return Result.success(list);
    }

    @GetMapping("/informationCard")
    public Result searchByIds(@RequestParam List<Integer> ids){
        log.info("search architecture by ids: {}", ids);
        return Result.success(architectureService.searchByIds(ids));
    }

    @GetMapping("/detail/{id}")
    public Result searchDetailById(@PathVariable Integer id){
        log.info("search architecture detail by id: {}", id);
        Architecture a=architectureService.searchDetailById(id);
        return Result.success(a);
    }

    @GetMapping("/random")
    public Result searchRandom(){
        log.info("search randomly");
        return Result.success(architectureService.searchRandom());
    }
}
