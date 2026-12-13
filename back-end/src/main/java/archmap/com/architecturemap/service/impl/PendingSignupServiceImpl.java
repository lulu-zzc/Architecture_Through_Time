package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.dto.SignupRequestDTO;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.mapper.PendingSignupMapper;
import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.PendingSignup;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.MailerService;
import archmap.com.architecturemap.service.PendingSignupService;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.utils.JwtUtils;
import archmap.com.architecturemap.utils.PasswordPolicy;
import archmap.com.architecturemap.utils.PasswordUtils;
import archmap.com.architecturemap.utils.VerificationCode;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;


@Service
@Slf4j
public class PendingSignupServiceImpl implements PendingSignupService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PendingSignupMapper pendingSignupMapper;
    @Autowired
    private VerificationCode signupCode;
    @Autowired
    private MailerService mailer;
    @Autowired
    private UserService userService;


    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private void validateProfile(SignupRequestDTO request){
        if (request.getUsername()==null || request.getUsername().isBlank() || request.getUsername().length() > 20)
            throw badRequest("Invalid username");
        if (request.getEmail()== null || request.getEmail().length() > 100 || !request.getEmail().strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw badRequest("Invalid email");
        if (request.getBio()!= null && request.getBio().length() > 300)
            throw badRequest("Bio too long");
        if (request.getCity() != null && request.getCity().length() > 100)
            throw badRequest("City too long");
    }

    @Override
    @Transactional
    public VerificationCodeChallengeVO requestSignup(SignupRequestDTO request) {
        if (request == null) throw badRequest("Missing request body");
        validateProfile(request);
        PasswordPolicy.validate(request.getPassword());
        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);

        if (userMapper.haveUserByUsername(request.getUsername()) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        if (userMapper.haveUserByEmail(email) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");

        LocalDateTime now = LocalDateTime.now();
        PendingSignup old = pendingSignupMapper.lockByEmail(email);
        if (old != null && now.isBefore(old.getResendAfter())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before requesting another code");
        }
        if (old != null) pendingSignupMapper.deleteByEmail(email);

        String challengeId = UUID.randomUUID().toString();
        String code = signupCode.generate();
        PendingSignup pending = new PendingSignup();
        pending.setChallengeId(challengeId);
        pending.setEmail(email);
        pending.setUsername(request.getUsername());
        pending.setPasswordHash(PasswordUtils.hash(request.getPassword()));
        pending.setBio(request.getBio());
        pending.setCountry(request.getCountry());
        pending.setCity(request.getCity());
        pending.setCodeMac(signupCode.mac("signup",challengeId, code));
        pending.setExpiresTime(now.plusMinutes(10));
        pending.setResendAfter(now.plusSeconds(60));
        pending.setAttempts(0);
        pending.setCreatedTime(now);

        try {
            pendingSignupMapper.insert(pending);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before requesting another code");
        }

        try {
            mailer.sendSignupCode(email, code);
        } catch (MailException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not send verification email", e);
        }
        return new VerificationCodeChallengeVO(challengeId, 600, 60);
    }

    @Transactional
    @Override
    public LoginInfoVO verifySignup(VerifyVerificationCodeRequestDTO request) {
        if (request == null || request.getChallengeId() == null) throw badRequest("Missing challengeId");
        PendingSignup storedPending = pendingSignupMapper.lockByChallengeId(request.getChallengeId());

        if (storedPending == null) throw badRequest("Invalid or used challenge");
        if (!LocalDateTime.now().isBefore(storedPending.getExpiresTime()))
            throw new ResponseStatusException(HttpStatus.GONE, "Code expired");
        if (storedPending.getAttempts() >= 5)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts");
        if (!signupCode.matches("signup", request.getChallengeId(), request.getCode(), storedPending.getCodeMac())) {
            pendingSignupMapper.incrementAttempts(request.getChallengeId());
            LoginInfoVO loginInfo=new LoginInfoVO();
            loginInfo.setValid(false);
            return loginInfo;
        }
        if (userMapper.haveUserByEmail(storedPending.getEmail()) != null || userMapper.haveUserByUsername(storedPending.getUsername()) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or username already exists");

        LocalDateTime now = LocalDateTime.now();
        User user = new User();
        user.setUsername(storedPending.getUsername());
        user.setPassword(storedPending.getPasswordHash());
        user.setEmail(storedPending.getEmail());
        user.setBio(storedPending.getBio());
        user.setCountry(storedPending.getCountry());
        user.setCity(storedPending.getCity());
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setEmailVerifiedTime(now);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or username already exists", e);
        }

        int deleted = pendingSignupMapper.deleteByChallengeId(request.getChallengeId());
        if (deleted != 1) throw new IllegalStateException("Deleted pending signup rows: " + deleted);

        user.setId(userMapper.haveUserByUsername(user.getUsername()));
        if (user.getId() == null) throw new IllegalStateException("New user ID was not returned");
        User createdUser = userMapper.searchById(user.getId());
        if (createdUser == null) throw new IllegalStateException("New user could not be reloaded");
        user.setAvatar(createdUser.getAvatar());
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("avatar", user.getAvatar());
        String jwt = JwtUtils.generatedJwt(claims);
        return new LoginInfoVO(user.getId(), user.getUsername(), user.getAvatar(), jwt, true);
    }

    @Override
    @Scheduled(initialDelay = 60_000, fixedDelay = 3_600_000)
    public void clean() {
        int deleted = pendingSignupMapper.deleteExpired();
        log.info("Expired pending signups removed: {}", deleted);
    }
}
