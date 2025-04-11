package test.wopi.demo.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.UriUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import test.wopi.demo.service.AccessTokenService;
import test.wopi.demo.util.WopiHeaderUtil;

import java.util.Enumeration;
import java.io.BufferedReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用于拦截 WOPI 请求并验证 access_token 的拦截器
 */
@Component
public class AccessTokenInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AccessTokenInterceptor.class);

    @Autowired
    private AccessTokenService accessTokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        log.info("Request Method: {}", request.getMethod());
//        log.info("Request URI: {}", request.getRequestURI());
//        Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames.hasMoreElements()) {
//            String headerName = headerNames.nextElement();
//            log.info("Header: {} -> {}", headerName, request.getHeader(headerName));
//        }
//
//        // Log request parameters
//        Enumeration<String> parameterNames = request.getParameterNames();
//        while (parameterNames.hasMoreElements()) {
//            String paramName = parameterNames.nextElement();
//            log.info("Parameter: {} -> {}", paramName, request.getParameter(paramName));
//        }

        // Log request body
        /*StringBuilder requestBody = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                requestBody.append(line);
            }
        }
        log.info("Request Body: {}", requestBody.toString());
        log.info("\n");*/
        System.out.println("\n");

        // 1. 提取 access_token（支持 URL 参数 和 Authorization Header）
        String accessToken = request.getParameter("access_token");
        if (accessToken == null) {
            String authHeader = request.getHeader("Authorization");
            accessToken = WopiHeaderUtil.extractAccessToken(authHeader);
        }

        // 2. 提取 fileId（从 URL 中解析）
        String uri = UriUtils.decode(request.getRequestURI(), "UTF-8");
        String fileId = extractFileIdFromUri(uri);

        // 3. 校验
        if (fileId == null || accessToken == null || !accessTokenService.isValid(fileId, accessToken)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid or missing access_token");
            return false;
        }

        return true;
    }

    private String extractFileIdFromUri(String uri) {
        // 假设 URL 模式为 /wopi/files/{fileId}/...
        String[] segments = uri.split("/");
        for (int i = 0; i < segments.length - 1; i++) {
            if ("files".equals(segments[i])) {
                return segments[i + 1];
            }
        }
        return null;
    }
}

