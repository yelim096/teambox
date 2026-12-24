package com.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

public class DBConnection {
	private DBConnection() {}

	// 커넥션을 static 필드에 두면 동시에 들어온 요청이 같은 커넥션을 받을 수 있다.
	// 지역 변수로 받아 호출할 때마다 커넥션 풀에서 꺼낸 커넥션을 그대로 돌려준다.
	public static Connection getConnection() {
		Connection conn = null;
		try {
			Context ctx = new InitialContext();
			DataSource ds = (DataSource) ctx.lookup("java:comp/env/jdbc/teambox");
			conn = ds.getConnection();
			conn.setAutoCommit(false);
			return conn;
		}catch(Exception e) {
			System.out.println(e.getMessage());
			close(conn);	// 꺼낸 뒤 설정에 실패한 커넥션은 풀에 돌려준다
			return null;
		}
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
