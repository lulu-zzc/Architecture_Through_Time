package archmap.com.architecturemap.utils;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class EmailLoginIpLimiter {
    private record Window(long startedAt, int count) {}
    private final ConcurrentHashMap<String, Window> windows =
            new ConcurrentHashMap<>();

    public void check(String ip) {
        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean(false);
        windows.compute(ip, (key, old) -> {
            if (old == null || now - old.startedAt() >= 60_000) {
                allowed.set(true);
                return new Window(now, 1);
            }
            if (old.count() < 10) {
                allowed.set(true);
                return new Window(old.startedAt(), old.count() + 1);
            }
            return old;
        });
        if (!allowed.get()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many code requests");
        }
    }

    @Scheduled(fixedDelay = 3_600_000)
    public void clean() {
        long now = System.currentTimeMillis();
        windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt() >= 60_000);
    }
}
