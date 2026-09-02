package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.vo.LoginInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/login")
public class LoginController {
    @Autowired
    private UserService userService;

    @PostMapping
    public Result selectByEmailAndPassword(@RequestBody User user){
        log.info("login user: {}", user);
        LoginInfoVO loginInfo=userService.selectByEmailAndPassword(user);
        if(loginInfo!=null) return Result.success(loginInfo);
        else return Result.error("Incorrect email or password");
    }
}
