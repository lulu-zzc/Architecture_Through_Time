package archmap.com.architecturemap.utils;

import archmap.com.architecturemap.service.MailerService;
import archmap.com.architecturemap.service.impl.PendingEmailChangeServiceImpl;
import archmap.com.architecturemap.service.impl.PendingEmailLoginServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class EmailNoticeListener {
    @Autowired
    private MailerService mailer;
    private static final Logger log = LoggerFactory.getLogger(EmailNoticeListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void notifyOldEmail(PendingEmailChangeServiceImpl.EmailChangedEvent event) {
        try {
            mailer.sendEmailChangedNotice(event.oldEmail());
        } catch (Exception e) {
            log.warn("Could not send old-email change notice", e);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(PendingEmailLoginServiceImpl.EmailLoginCodeRequestedEvent event) {
        try {
            mailer.sendEmailLoginCode(event.email(), event.code());
        } catch (Exception e) {
            log.warn("Email login code delivery failed", e);
        }
    }
}
