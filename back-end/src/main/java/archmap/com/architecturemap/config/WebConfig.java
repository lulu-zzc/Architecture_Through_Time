package archmap.com.architecturemap.config;

import archmap.com.architecturemap.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private TokenInterceptor tokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/login/*",
                        "/architecture/**",
                        "/style/**",
                        "/user/signup",
                        "/user/signup/*",
                        "/user/search",
                        "/user/search/*",
                        "/report",
                        "/country",
                        "/upload"
                );
    }
}
