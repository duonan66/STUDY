package com.learnpath.filter;

import com.learnpath.util.JwtUtil;
import com.learnpath.util.UserContext;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@WebFilter("/*")
public class TokenParseFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String token = httpRequest.getHeader("Authorization");
        if (token != null && !token.isEmpty()) {
            Long userId = JwtUtil.getUserId(token);
            if (userId != null) {
                UserContext.setCurrentUserId(userId);
            }
        }
        chain.doFilter(request, response);
    }
}
