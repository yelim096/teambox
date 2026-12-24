package com.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

public class DBConnection {
	private static Connection conn;
	private DBConnection() {}

	public static Connection getConnection() {		
		try {
			Context ctx = new InitialContext();
			DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/teambox");
			conn = ds.getConnection();
			conn.setAutoCommit(false);
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
		return conn;
	}
	
	public static void close(Connection conn) {
		try {
			if(conn != null && !conn.isClosed()) conn.close();
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public static void close(Statement stmt) {
		try {
			if(stmt != null && !stmt.isClosed()) stmt.close();
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public static void close(ResultSet rs) {
		try {
			if(rs != null && !rs.isClosed()) rs.close();
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}	
	
	public static void commit(Connection conn) {
		try {
			conn.commit();
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
	
	public static void rollback(Connection conn) {
		try {
			conn.rollback();
		}catch(Exception e) {
			System.out.println(e.getMessage());
		}
	}
	

}
