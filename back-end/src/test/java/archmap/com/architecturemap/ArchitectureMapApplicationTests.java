package archmap.com.architecturemap;

import archmap.com.architecturemap.service.impl.PendingSignupServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ArchitectureMapApplicationTests {

    @Autowired
    private PendingSignupServiceImpl pendingSignupService;

    @Test
    void cleanRuns() {
        pendingSignupService.clean();
    }
}
