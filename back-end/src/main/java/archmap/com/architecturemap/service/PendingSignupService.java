package archmap.com.architecturemap.service;

import archmap.com.architecturemap.dto.SignupRequestDTO;
import archmap.com.architecturemap.dto.VerifyVerificationCodeRequestDTO;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;

public interface PendingSignupService {
    VerificationCodeChallengeVO requestSignup(SignupRequestDTO signupRequestDTO) ;

    LoginInfoVO verifySignup(VerifyVerificationCodeRequestDTO request);

    void clean();
}
