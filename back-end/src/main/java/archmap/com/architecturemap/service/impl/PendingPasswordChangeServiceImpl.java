package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.dto.ConfirmPasswordCodeRequestDTO;
import archmap.com.architecturemap.mapper.PendingPasswordChangeMapper;
import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.PendingPasswordChange;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.MailerService;
import archmap.com.architecturemap.service.PendingPasswordChangeService;
import archmap.com.architecturemap.utils.PasswordPolicy;
import archmap.com.architecturemap.utils.PasswordUtils;
import archmap.com.architecturemap.utils.VerificationCode;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PendingPasswordChangeServiceImpl implements PendingPasswordChangeService {
    @Autowired
    private PendingPasswordChangeMapper pendingMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VerificationCode codeTool;
    @Autowired
    private MailerService mailer;

    private int secondsLeft(LocalDateTime now, LocalDateTime deadline) {
        long millis = Duration.between(now, deadline).toMillis();
        return (int) Math.max(0, (millis + 999) / 1000);
    }

    @Transactional
    @Override
    public VerificationCodeChallengeVO requestCode(Integer userId) {
        User user = userMapper.selectVerifiedPasswordEmailById(userId);
        if (user == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Verified email required");

        LocalDateTime now = LocalDateTime.now();
        PendingPasswordChange old = pendingMapper.lockByUserId(userId);
        if (old != null && now.isBefore(old.getResendAfter()))
            return new VerificationCodeChallengeVO(old.getChallengeId(), secondsLeft(now, old.getExpiresTime()), secondsLeft(now, old.getResendAfter()));
        if (old != null) pendingMapper.deleteByUserId(userId);

        String challengeId = UUID.randomUUID().toString();
        String code = codeTool.generate();
        PendingPasswordChange row = new PendingPasswordChange();
        row.setChallengeId(challengeId);
        row.setUserId(userId);
        row.setEmail(user.getEmail());
        row.setCodeMac(codeTool.mac("password-change", challengeId, code));
        row.setExpiresTime(now.plusMinutes(10));
        row.setResendAfter(now.plusSeconds(60));
        row.setAttempts(0);
        row.setCreatedTime(now);
        try {
            pendingMapper.insert(row);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please retry shortly");
        }

        try {
            mailer.sendPasswordChangeCode(user.getEmail(), code);
        } catch (MailException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not send verification email");
        }
        return new VerificationCodeChallengeVO(challengeId, 600, 60);
    }

    @Transactional
    @Override
    public boolean confirm(Integer userId, ConfirmPasswordCodeRequestDTO request) {
        if (request == null || request.getChallengeId() == null || request.getChallengeId().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");
        PasswordPolicy.validate(request.getNewPassword());
        PendingPasswordChange row = pendingMapper.lockByChallengeId(request.getChallengeId());
        if (row == null || !userId.equals(row.getUserId()) || !LocalDateTime.now().isBefore(row.getExpiresTime()) || row.getAttempts() >= 5)
            return false;

        if (!codeTool.matches("password-change", request.getChallengeId(), request.getCode(), row.getCodeMac())) {
            pendingMapper.incrementAttempts(request.getChallengeId());
            return false;
        }
        User user = userMapper.selectVerifiedPasswordEmailForUpdate(userId);
        if (user == null || !row.getEmail().equals(user.getEmail())) {
            pendingMapper.deleteByChallengeId(request.getChallengeId());
            return false;
        }
        userMapper.updatePassword(userId, PasswordUtils.hash(request.getNewPassword()), LocalDateTime.now());
        if (pendingMapper.deleteByChallengeId(request.getChallengeId()) != 1) {
            throw new IllegalStateException("Could not consume password code");
        }
        return true;
    }

    @Override
    @Scheduled(initialDelay = 60_000, fixedDelay = 3_600_000)
    public void clean() {
        pendingMapper.deleteExpired();
    }


}
