package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.SavedArchitecture;
import archmap.com.architecturemap.service.SavedArchitectureService;
import archmap.com.architecturemap.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/savedArchitecture")
public class SavedArchitectureController {
    @Autowired
    private SavedArchitectureService savedArchitectureService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @PostMapping
    public Result insert(@RequestHeader(value = "token", required = false) String token, @RequestBody SavedArchitecture savedArchitecture){
        Integer idUser = currentUserId(token);
        savedArchitecture.setIdUser(idUser);
        log.info("insert savedArchitecture: {}", savedArchitecture);
        savedArchitectureService.insert(savedArchitecture);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer id){
        Integer idUser = currentUserId(token);
        log.info("delete savedArchitecture: id={}, idUser={}", id,idUser);
        savedArchitectureService.delete(id,idUser);
        return Result.success();
    }

    @GetMapping
    public Result searchByUser(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer page){
        Integer idUser = currentUserId(token);
        log.info("search SavedArchitecture by user: page={}, idUser={}",page, idUser);
        return Result.success(savedArchitectureService.searchByUser(page, idUser));
    }

    @GetMapping("/haveSavedArch")
    public Result haveSavedArch(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer idArch) {
        if (idArch == null || idArch <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid architecture ID");
        Integer idUser = currentUserId(token);
        Integer savedId = savedArchitectureService.haveSavedArch(idArch, idUser);
        if (savedId == null) return Result.success(null);
        return Result.success(Map.of("id", savedId));
    }

    @DeleteMapping("/all")
    public Result deleteAll(@RequestHeader(value = "token", required = false) String token) {
        Integer idUser = currentUserId(token);
        log.info("delete all savedArchitecture: idUser={}", idUser);
        savedArchitectureService.deleteAll(idUser);
        return Result.success();
    }


}
