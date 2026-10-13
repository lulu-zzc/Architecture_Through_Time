package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.PendingEmailLoginService;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.utils.EmailLoginIpLimiter;
import archmap.com.architecturemap.vo.LoginInfoVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Slf4j
@RequestMapping("/login")
public class LoginController {
    @Autowired
    private UserService userService;
    @Autowired
    private EmailLoginIpLimiter ipLimiter;
    @Autowired
    private PendingEmailLoginService emailLoginService;

    @PostMapping
    public Result selectByEmailAndPassword(@RequestBody User user){
        LoginInfoVO loginInfo=userService.selectByEmailAndPassword(user);
        if(loginInfo!=null) return Result.success(loginInfo);
        else return Result.error("Incorrect email or password");
    }

    public record EmailLoginCodeRequest(String email) {}
    @PostMapping("/code/request")
    public Result requestEmailLoginCode(@RequestBody EmailLoginCodeRequest req, HttpServletRequest httpRequest) {
        String email=req.email();
        ipLimiter.check(httpRequest.getRemoteAddr());
        return Result.success(emailLoginService.requestCode(email == null ? null : email));
    }

    @PostMapping("/code/verify")
    public Result verifyEmailLoginCode(@RequestBody VerifyVerificationCodeRequestDTO request, HttpServletRequest httpRequest) {
        ipLimiter.check(httpRequest.getRemoteAddr());
        LoginInfoVO info = emailLoginService.verifyCode(request);
        if (info == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code");
        return Result.success(info);
    }

}
