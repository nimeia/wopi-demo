package test.wopi.demo.config;

import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.*;
import test.wopi.demo.interceptor.AccessTokenInterceptor;

/**
 * Configuration class for setting up the WOPI (Web Application Open Platform Interface) access token interceptor.
 * This configuration ensures that the {@link AccessTokenInterceptor} is applied to all paths under "/wopi/files/**",
 * except for the health check endpoint, which is excluded from the interception.
 */
@ConditionalOnProperty(
        name = "wopi.enable",
        havingValue = "true",
        matchIfMissing = true
)
@Order(Ordered.LOWEST_PRECEDENCE)
@Configuration
public class WopiAccessTokenInterceptorConfig implements WebMvcConfigurer {

    @Resource
    private AccessTokenInterceptor accessTokenInterceptor;

    /**
     * Configures the interceptor registry to add the access token interceptor for specific URL patterns.
     *
     * @param registry the registry to which the interceptors are added
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(accessTokenInterceptor)
                .addPathPatterns("/wopi/files/**")
                .excludePathPatterns("/health"); // 可排除无需验证的路径
    }
}