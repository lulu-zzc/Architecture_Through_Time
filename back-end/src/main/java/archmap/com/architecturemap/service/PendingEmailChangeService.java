package archmap.com.architecturemap.service;

import archmap.com.architecturemap.controller.UserController;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;

public interface PendingEmailChangeService {
    record EmailVerificationResult(boolean valid, int attemptsRemaining) {}

    VerificationCodeChallengeVO requestEmailChange(Integer userId, UserController.RequestEmailChangeRequest request);

    EmailVerificationResult verifyEmailChange(Integer userId, VerifyVerificationCodeRequestDTO request);

    void clean();
}
