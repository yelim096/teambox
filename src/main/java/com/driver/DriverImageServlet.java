package com.driver;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/driverImages/*")
public class DriverImageServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final String UPLOAD_DIR = "C:/upload/driver";

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String path = request.getPathInfo();

		if (path == null || path.equals("/") || path.contains("..")) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		String fileName = new File(path).getName();
		Path file = new File(UPLOAD_DIR, fileName).toPath().normalize();
		Path base = new File(UPLOAD_DIR).toPath().normalize();

		if (!file.startsWith(base) || !Files.exists(file) || !Files.isRegularFile(file)) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		String contentType = getServletContext().getMimeType(file.getFileName().toString());
		if (contentType == null) {
			contentType = "application/octet-stream";
		}

		response.setContentType(contentType);
		response.setContentLengthLong(Files.size(file));

		try (InputStream in = Files.newInputStream(file); OutputStream out = response.getOutputStream()) {
			byte[] buffer = new byte[8192];
			int length;
			while ((length = in.read(buffer)) != -1) {
				out.write(buffer, 0, length);
			}
		}
	}
}
