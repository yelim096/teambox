package com.delivery;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.HashMap;

import org.json.simple.JSONArray;

import com.view.ViewResolver;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("*.delivery")
public class DeliveryServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	private void doProcess(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		Enumeration<String> paramNames =  request.getParameterNames();
		
		// 입력 정보 dto와 vo에 담기
		DeliveryDTO dto = new DeliveryDTO(); 
		DeliveryHistoryDTO vo = new DeliveryHistoryDTO();
		while(paramNames.hasMoreElements()) {
			String name = paramNames.nextElement();
			String value = request.getParameter(name); 
			
			switch(name) {
				case "did" :  dto.setDid(Integer.parseInt(value)); vo.setDid(Integer.parseInt(value)); break;
				case "statuses" : dto.setStatuses(value); vo.setStatuses(value); break;
				case "tr_num" : dto.setTr_num(Long.parseLong(value)); break;
				case "snd_nm" : dto.setSnd_nm(value); break;
				case "snd_tel" : dto.setSnd_tel(value); break;
				case "rcv_nm" : dto.setRcv_nm(value); break;
				case "rcv_tel" : dto.setRcv_tel(value); break;
				case "address" : dto.setAddress(value); break;
				case "mgr" : dto.setMgr(value); break;
				
				case "id" : vo.setId(Integer.parseInt(value)); break;
				case "dt" : vo.setDt(value); break;
				case "login_id" : vo.setLogin_id(value); break;
				case "branch" : vo.setBranch(value); break;
			}
		}

		String path = request.getServletPath(); 
		
		if(path.contains("logout")) {
			HttpSession session = request.getSession();
			String loginid = (String) session.getAttribute("loginId");
			session.invalidate(); 
//			if(loginid!=null && loginid.equals("admin")) {
//				response.sendRedirect("/login");
//			}
			response.sendRedirect("/login.jsp");
			return;
		}
		
		DeliveryHandler handler = new DeliveryHandler();
		HashMap<String, DeliveryInterface> handlerMapper = handler.getHandler();		
		
		DeliveryInterface controller = handlerMapper.get(path);
		String urlPath = controller.execute(dto, vo, request); 
		
		if(urlPath == null) {
			JSONArray data = (JSONArray) request.getAttribute("jsonData");
			response.getWriter().print(data);
			return;
		}
		
		ViewResolver view = new ViewResolver();
		
		if(urlPath.startsWith("redirect:")) {
			// webapp폴더안의 파일을 연결할때의 조건문
			urlPath = urlPath.replace("redirect:", "") + view.getSuffix();

		}
		else if (urlPath.startsWith("json:")) {
			// 비동기통신 시
			response.setContentType("text/plain;charset=utf-8");
			PrintWriter out = response.getWriter();
			out.print(urlPath.replace("json:", ""));
			out.flush();
			return;

		}
		else if (!urlPath.endsWith(".delivery")) {
			// "/WEB-INF"폴더 안의 파일을 연결할때의 조건문
			urlPath = view.getPrefix() + urlPath + view.getSuffix();
		}
		
		RequestDispatcher dis = request.getRequestDispatcher(urlPath);
		dis.forward(request, response);
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doProcess(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		doProcess(request, response);
	}

}
