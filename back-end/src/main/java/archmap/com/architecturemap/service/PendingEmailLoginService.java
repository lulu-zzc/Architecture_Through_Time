package archmap.com.architecturemap.service;

import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;

public interface PendingEmailLoginService {
    VerificationCodeChallengeVO requestCode(String requestedEmail);

    LoginInfoVO verifyCode(VerifyVerificationCodeRequestDTO request);

    void clean();
}
