package org.example.springboot.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.springboot.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT拦截器 - 在请求到达Controller之前进行Token验证
 * 实现HandlerInterceptor接口，重写preHandle方法
 * 拦截所有/api/**请求，除了登录和注册接口
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 注入JWT工具类，用于Token的解析和验证
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 请求预处理方法 - 在Controller执行前调用
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器对象
     * @return true=继续执行，false=拦截请求
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 设置响应编码，防止中文乱码
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        // 从请求头中获取Token（前端需在请求头中携带token字段）
        String token = request.getHeader("token");

        // 情况1：Token为空（未登录或未携带Token）
        if (token == null || token.isEmpty()) {
            System.out.println("未收到token，使用默认测试用户user");
            request.setAttribute("username", "user");  // 设置默认测试用户
            return true;  // 继续执行（宽松模式）
        }

        // 情况2：Token无效（签名错误、过期等）
        if (!jwtUtil.validateToken(token)) {
            System.out.println("token无效，使用默认测试用户user");
            request.setAttribute("username", "user");  // 设置默认测试用户
            return true;  // 继续执行（宽松模式）
        }

        // 情况3：Token有效，提取用户名存入请求属性
        String username = jwtUtil.getUsernameFromToken(token);
        request.setAttribute("username", username);  // 后续Controller可通过request获取
        return true;
    }
}
