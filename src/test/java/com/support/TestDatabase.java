package com.support;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.spi.InitialContextFactory;

import org.apache.tomcat.dbcp.dbcp2.BasicDataSource;

import jakarta.servlet.ServletContext;

// 실제 MariaDB에 붙어 테스트한다. 테이블을 지우고 다시 만들기 때문에 이름이 _test로 끝나는 DB만 허용한다.
public class TestDatabase implements InitialContextFactory {
	private static final String URL = env("TEAMBOX_TEST_DB_URL", "jdbc:mariadb://localhost:3306/teambox_test");
	private static final BasicDataSource DATA_SOURCE = createDataSource();

	private static String env(String name, String defaultValue) {
		String value = System.getenv(name);
		return value == null || value.isBlank() ? defaultValue : value;
	}

	private static BasicDataSource createDataSource() {
		if (!URL.replaceFirst("\\?.*$", "").endsWith("_test")) {
			throw new IllegalStateException("테스트 DB 이름은 _test로 끝나야 합니다: " + URL);
		}
		BasicDataSource ds = new BasicDataSource();
		ds.setDriverClassName("org.mariadb.jdbc.Driver");
		ds.setUrl(URL);
		ds.setUsername(env("TEAMBOX_TEST_DB_USER", "root"));
		ds.setPassword(env("TEAMBOX_TEST_DB_PASSWORD", ""));
		// 서비스의 context.xml과 같은 설정
		ds.setMaxTotal(100);
		ds.setMaxIdle(100);
		return ds;
	}

	// 테이블을 새로 만들고, 서비스 코드가 JNDI로 이 DB를 찾게 한다.
	public static void reset() throws Exception {
		System.setProperty(Context.INITIAL_CONTEXT_FACTORY, TestDatabase.class.getName());

		try (Connection conn = DATA_SOURCE.getConnection(); Statement st = conn.createStatement()) {
			for (String table : new String[] { "admin_list", "delivery", "delivery_history", "driver_list", "imgfile", "notice", "spot" }) {
				st.execute("DROP TABLE IF EXISTS " + table);
			}
			String script = Files.readString(Path.of("db/teambox.sql")).replaceAll("(?m)^--.*$", "");
			for (String sql : script.split(";\\s*\\R")) {
				String trimmed = sql.trim();
				if (trimmed.isEmpty() || trimmed.startsWith("CREATE DATABASE") || trimmed.startsWith("USE ")) continue;
				st.execute(trimmed);
			}
		}
	}

	// 서비스 코드가 WEB-INF의 SQL 파일을 읽을 수 있게 하는 최소한의 ServletContext
	public static ServletContext servletContext() {
		return (ServletContext) Proxy.newProxyInstance(TestDatabase.class.getClassLoader(),
				new Class<?>[] { ServletContext.class }, (proxy, method, args) -> {
					if (method.getName().equals("getResourceAsStream")) {
						return Files.newInputStream(Path.of("src/main/webapp" + args[0]));
					}
					throw new UnsupportedOperationException(method.getName());
				});
	}

	public static String queryString(String sql, Object... params) throws SQLException {
		try (Connection conn = DATA_SOURCE.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getString(1) : null;
			}
		}
	}

	public static void execute(String sql, Object... params) throws SQLException {
		try (Connection conn = DATA_SOURCE.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
			ps.executeUpdate();
		}
	}

	@Override
	public Context getInitialContext(Hashtable<?, ?> environment) throws NamingException {
		return new InitialContext(true) {
			@Override
			public Object lookup(String name) {
				return DATA_SOURCE;
			}
		};
	}
}
