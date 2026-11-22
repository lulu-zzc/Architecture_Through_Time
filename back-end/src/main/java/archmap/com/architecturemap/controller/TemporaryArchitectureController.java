package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.InsertArchStatus;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.TemporaryArchitecture;
import archmap.com.architecturemap.service.TemporaryArchitectureService;
import archmap.com.architecturemap.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/temporaryArchitecture")
public class TemporaryArchitectureController {
    @Autowired
    private TemporaryArchitectureService temporaryArchitectureService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @PostMapping
    public Result insert(@RequestHeader(value = "token", required = false) String token, @RequestBody TemporaryArchitecture temporaryArchitecture){
        temporaryArchitecture.setIdUser(currentUserId(token));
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
    public Result searchByUser(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer page){
        Integer idUser = currentUserId(token);
        if (page == null || page < 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be at least 1");
        log.info("seach temporaryArchitecture by user: user={} page={}", idUser, page);
        return Result.success(temporaryArchitectureService.searchByUser(idUser, page));
    }
}
