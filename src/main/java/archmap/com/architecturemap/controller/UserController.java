package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/signup")
    public Result insert(@RequestBody User user){
        log.info("insert user:{}", user);
        Integer i=userService.insert(user);
        if(i==1) return Result.error("Email already exists.");
        if(i==2) return Result.error("Username already exists.");
        return Result.success(user);
    }

    @DeleteMapping
    public Result delete (Integer id){
        log.info("delete user, id={}", id);
        userService.delete(id);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody User user){
        log.info("update user:{}", user);
        userService.update(user);
        return Result.success();
    }

    @PutMapping("/avatar")
    public Result updateAvatar(@RequestBody User user){
        log.info("update user's avatar: id={}, newAvatar={}", user.getId(), user.getAvatar());
        userService.updateAvatar(user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestBody User user){
        log.info("update user's password: id={}, newAvatar={}", user.getId(), user.getPassword());
        userService.updatePassword(user);
        return Result.success();
    }

    @PutMapping("/email")
    public Result updateEmail(@RequestBody User user){
        log.info("update user's email: id={}, newAvatar={}", user.getId(), user.getEmail());
        userService.updateEmail(user);
        return Result.success();
    }

    @GetMapping("/search")
    public Result searchById(Integer id){
        log.info("search user by id:{}", id);
        return Result.success(userService.searchById(id));
    }
}
