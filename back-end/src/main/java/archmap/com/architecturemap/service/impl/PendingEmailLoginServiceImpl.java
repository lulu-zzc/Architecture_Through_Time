package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.mapper.PendingEmailLoginMapper;
import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.PendingEmailLogin;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.PendingEmailLoginService;
import archmap.com.architecturemap.utils.JwtUtils;
import archmap.com.architecturemap.utils.VerificationCode;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class PendingEmailLoginServiceImpl implements PendingEmailLoginService {
    @Autowired
    private PendingEmailLoginMapper pendingMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VerificationCode codeTool;

    private ApplicationEventPublisher events;

    public PendingEmailLoginServiceImpl(ApplicationEventPublisher events) {
        this.events = events;
    }

    private int secondsLeft(LocalDateTime now, LocalDateTime deadline) {
        long millis = Duration.between(now, deadline).toMillis();
        return (int) Math.max(0, (millis + 999) / 1000);
    }

    public record EmailLoginCodeRequestedEvent(String email, String code) {}

    @Transactional
    @Override
    public VerificationCodeChallengeVO requestCode(String requestedEmail) {
        if (requestedEmail == null || requestedEmail.length() > 100 || !requestedEmail.strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email");
        String email = requestedEmail.strip().toLowerCase(Locale.ROOT);
        LocalDateTime now = LocalDateTime.now();
        PendingEmailLogin old = pendingMapper.lockByEmail(email);
        if (old != null && now.isBefore(old.getResendAfter())) {
            return new VerificationCodeChallengeVO(old.getChallengeId(), secondsLeft(now, old.getExpiresTime()), secondsLeft(now, old.getResendAfter()));
        }
        if (old != null) pendingMapper.deleteByEmail(email);

        User user = userMapper.selectVerifiedByEmail(email);
        String challengeId = UUID.randomUUID().toString();
        String code = codeTool.generate();
        PendingEmailLogin row = new PendingEmailLogin();
        row.setChallengeId(challengeId);
        row.setEmail(email);
        row.setUserId(user == null ? null : user.getId());
        row.setCodeMac(codeTool.mac("email-login", challengeId, code));
        row.setExpiresTime(now.plusMinutes(10));
        row.setResendAfter(now.plusSeconds(60));
        row.setAttempts(0);
        row.setCreatedTime(now);
        try {
            pendingMapper.insert(row);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please retry shortly", e);
        }
        if (user != null) {
            events.publishEvent(new EmailLoginCodeRequestedEvent(email, code));
        }
        return new VerificationCodeChallengeVO(challengeId, 600, 60);
    }

    @Transactional
    @Override
    public LoginInfoVO verifyCode(VerifyVerificationCodeRequestDTO request) {
        if (request == null || request.getChallengeId() == null) return null;
        PendingEmailLogin row = pendingMapper.lockByChallengeId(request.getChallengeId());
        if (row == null || !LocalDateTime.now().isBefore(row.getExpiresTime()) || row.getAttempts() >= 5) return null;

        if (row == null || !LocalDateTime.now().isBefore(row.getExpiresTime()) ) return null;

        if (!codeTool.matches("email-login", request.getChallengeId(), request.getCode(), row.getCodeMac())) {
            pendingMapper.incrementAttempts(request.getChallengeId());
            return null;
        }
        if (row.getUserId() == null) {
            pendingMapper.incrementAttempts(request.getChallengeId());
            return null;
        }
        User user = userMapper.selectVerifiedForCodeLoginById(row.getUserId());
        if (user == null || !row.getEmail().equals(user.getEmail())) {
            pendingMapper.deleteByChallengeId(request.getChallengeId());
            return null;
        }
        if (pendingMapper.deleteByChallengeId(request.getChallengeId()) != 1) {
            throw new IllegalStateException("Could not consume login challenge");
        }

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
        int emailLogins = pendingMapper.deleteExpired();
        log.info("Expired pending records removed: emailLogins={}", emailLogins);
    }

}
