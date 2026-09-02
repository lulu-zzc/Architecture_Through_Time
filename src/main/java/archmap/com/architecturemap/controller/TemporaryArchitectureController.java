package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.InsertArchStatus;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import archmap.com.architecturemap.service.TemporaryArchitectureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/temporaryArchitecture")
public class TemporaryArchitectureController {
    @Autowired
    private TemporaryArchitectureService temporaryArchitectureService;

    @PostMapping
    public Result insert(@RequestBody TemporaryArchitecture temporaryArchitecture){
        log.info("insert temporaryArchitecture: {}", temporaryArchitecture);
        InsertArchStatus status=temporaryArchitectureService.insert(temporaryArchitecture);
        switch(status){
            case SUCCESS:
                return Result.success();
            case EXISTS:
                return Result.error("The architecture already exists.");
            case PENDING:
                return Result.error("Someone has already submitted this architecture. It is currently pending approval.");
            default:
                return Result.error("Operation failed.");
        }
    }

    @GetMapping
    public Result searchByUser(Integer idUser, Integer page){
        log.info("seach temporaryArchitecture by user: user={} page={}", idUser, page);
        return Result.success(temporaryArchitectureService.searchByUser(idUser, page));
    }
}
