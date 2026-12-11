package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.dto.ConfirmPasswordCodeRequestDTO;
import archmap.com.architecturemap.dto.SignupRequestDTO;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.PendingEmailChangeService;
import archmap.com.architecturemap.service.PendingPasswordChangeService;
import archmap.com.architecturemap.service.PendingSignupService;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.utils.JwtUtils;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.UserUpdatePasswordVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private PendingSignupService pendingSignupService;
    @Autowired
    private PendingEmailChangeService emailChangeService;
    @Autowired
    private PendingPasswordChangeService passwordChangeService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid or expired token");
        }
    }

    @PostMapping("/signup")
    public Result requestSignup(@RequestBody SignupRequestDTO signupRequestDTO){
        return Result.success(pendingSignupService.requestSignup(signupRequestDTO));
    }

    @PostMapping("/signup/verify")
    public Result verifySignup(@RequestBody VerifyVerificationCodeRequestDTO request) {
        LoginInfoVO result = pendingSignupService.verifySignup(request);
        if (!result.getValid())  throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect verification code");
        return Result.success(result);
    }

    @DeleteMapping
    public Result delete (@RequestHeader(value = "token", required = false)String token){
        Integer userId = currentUserId(token);
        log.info("delete user, id={}", userId);
        userService.delete(userId);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestHeader(value = "token", required = false) String token, @RequestBody User user){
        Integer userId = currentUserId(token);
        log.info("User profile update requested, userId={}", userId);
        userService.update(userId, user);
        return Result.success();
    }

    @PutMapping("/avatar")
    public Result updateAvatar(@RequestHeader(value = "token", required = false) String token, @RequestBody User user){
        Integer userId = currentUserId(token);
        log.info("update user's avatar: id={}, newAvatar={}", userId, user.getAvatar());
        userService.updateAvatar(userId, user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestHeader(value = "token", required = false) String token, @RequestBody UserUpdatePasswordVO userUpdatePasswordVO){
        Integer userId = currentUserId(token);
        log.info("update user's password: userId={}", userId);
        userService.updatePassword(userId, userUpdatePasswordVO.getCurrentPassword(), userUpdatePasswordVO.getNewPassword());
        return Result.success();
    }

    @PutMapping("/email")
    public Result updateEmail(@RequestHeader(value = "token", required = false) String token, @RequestBody VerifyVerificationCodeRequestDTO request) {
        Integer userId = currentUserId(token);
        PendingEmailChangeService.EmailVerificationResult verification = emailChangeService.verifyEmailChange(userId, request);
        if (!verification.valid())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect verification code. " + verification.attemptsRemaining() + " attempts left");
        return Result.success();
    }

    public record RequestEmailChangeRequest(String currentPassword, String newEmail) {}
    @PostMapping("/email/change-request")
    public Result requestEmailChange(@RequestHeader(value = "token", required = false) String token, @RequestBody RequestEmailChangeRequest request) {
        Integer userId = currentUserId(token);
        return Result.success(emailChangeService.requestEmailChange(userId, request));
    }

    @GetMapping("/search")
    public Result searchById(Integer id){
        log.info("search user by id:{}", id);
        return Result.success(userService.searchById(id));
    }

    @GetMapping("/me")
    public Result searchSelf(@RequestHeader(value = "token", required = false) String token) {
        Integer userId = currentUserId(token);
        return Result.success(userService.searchSelf(userId));
    }

    @PostMapping("/password/code/request")
    public Result requestPasswordChangeCode(@RequestHeader(value = "token", required = false) String token) {
        Integer userId = currentUserId(token);
        return Result.success(passwordChangeService.requestCode(userId));
    }

    @PutMapping("/password/code")
    public Result confirmPasswordChange(@RequestHeader(value = "token", required = false) String token, @RequestBody ConfirmPasswordCodeRequestDTO request) {
        Integer userId = currentUserId(token);
        if (!passwordChangeService.confirm(userId, request))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code");
        return Result.success();
    }

    @GetMapping("/search/batch")
    public Result searchByIds(@RequestParam List<Integer> ids) {
        log.info("search user by ids:{}", ids);
        if (ids.isEmpty() || ids.size() > 100 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide 1 to 100 valid user IDs");
        return Result.success(userService.searchByIds(ids));
    }
}
