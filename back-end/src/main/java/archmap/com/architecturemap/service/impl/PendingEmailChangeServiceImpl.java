package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.controller.UserController;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.mapper.PendingEmailChangeMapper;
import archmap.com.architecturemap.mapper.UserMapper;
import archmap.com.architecturemap.pojo.PendingEmailChange;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.MailerService;
import archmap.com.architecturemap.service.PendingEmailChangeService;
import archmap.com.architecturemap.utils.PasswordUtils;
import archmap.com.architecturemap.utils.VerificationCode;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@Slf4j
public class PendingEmailChangeServiceImpl implements PendingEmailChangeService {
    @Autowired
    private PendingEmailChangeMapper pendingMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VerificationCode codeTool;
    @Autowired
    private MailerService mailer;

    private ApplicationEventPublisher events;

    public PendingEmailChangeServiceImpl(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Transactional
    @Override
    public VerificationCodeChallengeVO requestEmailChange(Integer userId, UserController.RequestEmailChangeRequest req) {
        if (req == null || req.currentPassword() == null || req.currentPassword().isBlank() || req.newEmail() == null || req.newEmail().length() > 100 || !req.newEmail().strip().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");

        String newEmail = req.newEmail().strip().toLowerCase(Locale.ROOT);
        User user = userMapper.selectSelfById(userId);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");

        String storedPassword = userMapper.selectPasswordById(userId);
        if (!PasswordUtils.matches(req.currentPassword(), storedPassword))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Current password is incorrect");
        if (newEmail.equals(user.getEmail().strip().toLowerCase(Locale.ROOT)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New email is the same as current email");
        if (userMapper.haveUserByEmail(newEmail) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");

        LocalDateTime now = LocalDateTime.now();
        PendingEmailChange old = pendingMapper.lockByUserId(userId);
        if (old != null && now.isBefore(old.getResendAfter())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before requesting another code");
        }
        if (old != null) pendingMapper.deleteByUserId(userId);

        String challengeId = UUID.randomUUID().toString();
        String code = codeTool.generate();
        PendingEmailChange row = new PendingEmailChange();
        row.setChallengeId(challengeId);
        row.setUserId(userId);
        row.setOldEmail(user.getEmail());
        row.setNewEmail(newEmail);
        row.setCodeMac(codeTool.mac("email-change", challengeId, code));
        row.setExpiresTime(now.plusMinutes(10));
        row.setResendAfter(now.plusSeconds(60));
        row.setAttempts(0);
        row.setCreatedTime(now);
        try {
            pendingMapper.insert(row);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Please wait before requesting another code", e);
        }
        try {
            mailer.sendEmailChangeCode(newEmail, code);
        } catch (MailException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not send verification email", e);
        }
        return new VerificationCodeChallengeVO(challengeId, 600, 60);
    }

    public record EmailChangedEvent(String oldEmail) {}
    @Override
    @Transactional
    public PendingEmailChangeService.EmailVerificationResult verifyEmailChange(Integer userId, VerifyVerificationCodeRequestDTO req) {
        if (req == null || req.getChallengeId() == null || req.getChallengeId().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing challengeId");

        PendingEmailChange row = pendingMapper.lockByChallengeId(req.getChallengeId());
        if (row == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or used challenge");
        if (!userId.equals(row.getUserId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Challenge belongs to another user");
        if (!LocalDateTime.now().isBefore(row.getExpiresTime()))
            throw new ResponseStatusException(HttpStatus.GONE, "Code expired");
        if (row.getAttempts() >= 5)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts");

        if (!codeTool.matches("email-change", req.getChallengeId(), req.getCode(), row.getCodeMac())) {
            pendingMapper.incrementAttempts(req.getChallengeId());
            int attemptsRemaining = Math.max(0, 5 - row.getAttempts() - 1);
            return new PendingEmailChangeService.EmailVerificationResult(false, attemptsRemaining);
        }

        User current = userMapper.selectSelfById(userId);
        if (current == null || !row.getOldEmail().equals(current.getEmail()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Current email changed; request a new code");
        if (userMapper.haveUserByEmail(row.getNewEmail()) != null)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");

        int updated;
        try {
            updated = userMapper.updateEmail(userId, row.getOldEmail(), row.getNewEmail(), LocalDateTime.now());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", e);
        }
        if (updated != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Current email changed; request a new code");
        }
        pendingMapper.deleteByChallengeId(req.getChallengeId());
        events.publishEvent(new EmailChangedEvent(row.getOldEmail()));
        return new PendingEmailChangeService.EmailVerificationResult(true, 0);
    }

    @Override
    @Scheduled(initialDelay = 60_000, fixedDelay = 3_600_000)
    public void clean() {
        int emailChanges = pendingMapper.deleteExpired();
        log.info("Expired pending records removed:, emailChanges={}", emailChanges);
    }
}
