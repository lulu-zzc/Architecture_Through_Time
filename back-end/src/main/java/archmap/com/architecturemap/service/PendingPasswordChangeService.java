package archmap.com.architecturemap.service;

import archmap.com.architecturemap.dto.ConfirmPasswordCodeRequestDTO;
import archmap.com.architecturemap.vo.VerificationCodeChallengeVO;

public interface PendingPasswordChangeService {
    VerificationCodeChallengeVO requestCode(Integer userId);

    boolean confirm(Integer userId, ConfirmPasswordCodeRequestDTO request);

    void clean();
}
