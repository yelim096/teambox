package com.driver;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;

import org.apache.commons.fileupload2.core.FileItemInput;
import org.apache.commons.fileupload2.core.FileItemInputIterator;
import org.apache.commons.fileupload2.jakarta.JakartaServletFileUpload;
import org.apache.commons.io.IOUtils;

import com.notice.NoticeDTO;
import com.notice.NoticeService;
import com.view.ViewResolver;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("*.driver")
public class DriverServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private DriverService driverService;
	private NoticeService noticeService;
	private DriverHandler handler = new DriverHandler();

	@Override
	public void init() throws ServletException {
		driverService = new DriverService(getServletContext());
		noticeService = new NoticeService(getServletContext());
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doProcess(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doProcess(request, response);
	}

	protected void doProcess(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String path = request.getServletPath();

		if (path.contains("logout")) {
			HttpSession session = request.getSession();
			session.invalidate();
//			response.sendRedirect(request.getContextPath() + "/driver_login.driver");
			response.sendRedirect("/login.jsp");
			return;
		}

		String contentType = request.getContentType();
		DriverDTO dto = new DriverDTO();

		// 파일이 있는 등록 요청 처리
		if (contentType != null && contentType.contains("multipart/form-data")) {
			String fileUploadPath = "C:/upload/driver";
			File uploadDir = new File(fileUploadPath);

			if (!uploadDir.exists()) {
				uploadDir.mkdirs();
			}

			if (!JakartaServletFileUpload.isMultipartContent(request)) {
				response.getWriter().println("파일 업로드 요청이 아닙니다.");
				return;
			}

			JakartaServletFileUpload upload = new JakartaServletFileUpload();
			upload.setFileSizeMax(10 * 1024 * 1024);
			FileItemInputIterator iter = upload.getItemIterator(request);

			while (iter.hasNext()) {
				FileItemInput item = iter.next();

				if (item.isFormField()) {
					String paramValue = IOUtils.toString(item.getInputStream(), "UTF-8");

					if (paramValue != null && !paramValue.equals("")) {
						switch (item.getFieldName()) {
						case "driver_no":
							try {
								dto.setDriver_no(Integer.parseInt(paramValue));
							} catch (NumberFormatException e) {
								e.printStackTrace();
							}
							break;
						case "login_id":
							dto.setLogin_id(paramValue);
							break;
						case "password":
							dto.setPassword(paramValue);
							break;
						case "password_confirm":
							dto.setPassword_confirm(paramValue);
							break;
						case "driver_nm":
							dto.setDriver_nm(paramValue);
							break;
						case "driver_tel":
							dto.setDriver_tel(paramValue);
							break;
						case "spot_code":
							dto.setSpot_code(paramValue);
							break;
						case "driver_status":
							dto.setDriver_status(paramValue);
							break;
						}
					}
				} else {
					String originFileName = item.getName();

					if (originFileName != null && !originFileName.equals("")) {
						String ext = "";
						int dot = originFileName.lastIndexOf(".");

						if (dot != -1) {
							ext = originFileName.substring(dot);
						}

						String newFileName = UUID.randomUUID().toString() + ext;

						dto.setOriginal_img(originFileName);
						dto.setSaved_name(newFileName);
						dto.setFile_path(fileUploadPath + "/" + newFileName);

						File file = new File(uploadDir, newFileName);

						try (InputStream in = item.getInputStream();
								FileOutputStream fileout = new FileOutputStream(file)) {
							IOUtils.copy(in, fileout);
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
				}
			}
		} else {
			// 파일이 없는 일반 요청 - 파라미터들을 DTO 데이터로 묶는 작업
			Enumeration<String> paramNames = request.getParameterNames();

			while (paramNames.hasMoreElements()) {
				String paramName = paramNames.nextElement();
				String paramValue = request.getParameter(paramName);

				if (paramValue != null && !paramValue.equals("")) {
					switch (paramName) {
					case "driver_no":
						try {
							dto.setDriver_no(Integer.parseInt(paramValue));
						} catch (NumberFormatException e) {
						}
						break;
					case "login_id":
						dto.setLogin_id(paramValue);
						break;
					case "password":
						dto.setPassword(paramValue);
						break;
					case "password_confirm":
						dto.setPassword_confirm(paramValue);
						break;
					case "driver_nm":
						dto.setDriver_nm(paramValue);
						break;
					case "driver_tel":
						dto.setDriver_tel(paramValue);
						break;
					case "driver_status":
						dto.setDriver_status(paramValue);
						break;
					case "spot_code":
						dto.setSpot_code(paramValue);
						break;
					}
				}
			}
		}

		// 배송기사 대시보드 최신 공지사항 3개
		if ("/index.driver".equals(path) || "/driver_login.driver".equals(path)) {
			List<NoticeDTO> noticeList = noticeService.dashboardNoticeList();
			request.setAttribute("noticeList", noticeList);
			System.out.println("대시보드 공지사항 개수 : " + noticeList.size());
		}

		// Handler를 통한 컨트롤러 호출 분기
		DriverInterface controller = handler.get(path);

		if (controller == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "해당 경로를 처리할 컨트롤러가 없습니다: " + path);
			return;
		}

		String urlPath = controller.execute(request, dto);
		ViewResolver view = new ViewResolver();
		
		if(urlPath == null) {
			//배송상태 수정이 안된 경우 기존 페이지로 돌아가도록 처리 
			response.setContentType("text/html; charset=UTF-8");
			response.getWriter().append("<script>history.back();</script>");
			return;
		}

		if (urlPath.startsWith("redirect:")) {
			String redirectPath = urlPath.replace("redirect:", "");
			response.sendRedirect(request.getContextPath() + redirectPath + view.getSuffix());
			return;
		} else if (urlPath.startsWith("json:")) {
			response.setContentType("text/plain;charset=utf-8");
			PrintWriter out = response.getWriter();
			System.out.println("json데이터 : "+urlPath.replace("json:", ""));			
			out.print(urlPath.replace("json:", ""));
			out.flush();
			return;
		} else if (!urlPath.endsWith(".driver")) {
			// ViewResolver 프리픽스/서픽스 적용 (/WEB-INF/driver/... .jsp)
			urlPath = view.getPrefix() + urlPath + view.getSuffix();
		}

		// 최종 포워딩 처리
		RequestDispatcher dis = request.getRequestDispatcher(urlPath);
		dis.forward(request, response);
	}
}