package archmap.com.architecturemap.service;

import archmap.com.architecturemap.controller.UserController;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;

public interface PendingEmailChangeService {
    VerificationCodeChallengeVO requestEmailChange(Integer userId, UserController.RequestEmailChangeRequest request);

    boolean verifyEmailChange(Integer userId, VerifyVerificationCodeRequestDTO request);

    void clean();
}
