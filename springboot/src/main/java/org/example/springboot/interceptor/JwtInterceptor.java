package org.example.springboot.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.springboot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        String token = request.getHeader("token");

        if (token == null || token.isEmpty()) {
            System.out.println("未收到token，使用默认测试用户user");
            request.setAttribute("username", "user");
            return true;
        }

        if (!jwtUtil.validateToken(token)) {
            System.out.println("token无效，使用默认测试用户user");
            request.setAttribute("username", "user");
            return true;
        }

        String username = jwtUtil.getUsernameFromToken(token);
        request.setAttribute("username", username);
        return true;
    }
}
