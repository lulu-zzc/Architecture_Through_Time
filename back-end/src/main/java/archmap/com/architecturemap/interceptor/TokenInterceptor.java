package archmap.com.architecturemap.interceptor;

import archmap.com.architecturemap.utils.CurrentHolder;
import archmap.com.architecturemap.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(request.getRequestURI().contains("/login")) {
            return true;
        }
        String token=request.getHeader("token");
        if(token ==null||token.isEmpty()){
            log.info("empty JWT token");
            response.setStatus(401);
            return false;
        }
        try{
            Claims claims=JwtUtils.parseJwt(token);
            Long userId = ((Number) claims.get("id")).longValue();
            CurrentHolder.set(userId);
        }catch(Exception e){
            log.info("Authentication rejected: invalid or expired token");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        CurrentHolder.remove();
    }

}
