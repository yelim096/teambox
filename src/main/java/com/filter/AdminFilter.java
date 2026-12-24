package com.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("*.delivery")
public class AdminFilter implements Filter {

    @Override
    public void doFilter( ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

    	  HttpServletRequest req = (HttpServletRequest) request;

          HttpServletResponse res = (HttpServletResponse) response;

          // 현재 요청 URL
          String url = req.getServletPath();

          // 1. 관리자 로그인 요청은 필터 통과
          if ("/AdminLogin.delivery".equals(url)) {
              chain.doFilter(request, response);
              return;
          }
          
          // 2. 기존 세션 확인
          HttpSession session = req.getSession(false);

          // 3. 세션이 없거나 로그인 정보가 없으면 인덱스 페이지로 이동(30분 만료시)
          if (session == null ||session.getAttribute("loginId") == null) {
              res.sendRedirect(req.getContextPath() + "/login.jsp");
              return;
          }

          // 4. 관리자 권한 확인
          String role = (String) session.getAttribute("role");

          if (!"ADMIN".equals(role)) {res.sendError(HttpServletResponse.SC_FORBIDDEN,"관리자 권한이 없습니다.");

              return;
          }

          // 5. 관리자라면 요청 계속 진행
          chain.doFilter(request, response);
    }
}