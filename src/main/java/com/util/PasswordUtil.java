package com.util;

import org.mindrot.jbcrypt.BCrypt;

// 비밀번호는 BCrypt 해시로만 저장하고 비교한다.
public class PasswordUtil {
	private PasswordUtil() {}

	public static String hash(String password) {
		return BCrypt.hashpw(password, BCrypt.gensalt());
	}

	public static boolean matches(String password, String hash) {
		// 해시로 바꾸기 전의 평문이 남아 있으면 비교하지 않고 실패로 처리한다
		if (password == null || hash == null || !hash.startsWith("$2a$")) return false;
		return BCrypt.checkpw(password, hash);
	}
}
