package com.driver;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

public interface DriverInterface {
    public abstract String execute(HttpServletRequest request, DriverDTO dto)
            throws ServletException, IOException;
}
