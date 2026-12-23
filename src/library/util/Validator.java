package library.util;

import library.exception.LibraryException;

/**
 * 여러 클래스에서 공통으로 사용하는 입력값 검사 메소드를 모아 둔 클래스.
 */
public class Validator {

	private Validator() {
		// 객체를 만들지 않고 static 메소드만 사용한다.
	}

	// CSV 파일은 쉼표(,)로 항목을 구분하므로 쉼표가 들어간 값도 막는다.
	public static String requireText(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new LibraryException(fieldName + "을(를) 입력해 주세요.");
		}
		if (value.contains(",")) {
			throw new LibraryException(fieldName + "에는 쉼표(,)를 사용할 수 없습니다.");
		}
		return value.trim();
	}

	public static String requireSerialNumber(String serialNumber) {
		String trimmed = requireText(serialNumber, "일련번호");
		if (!trimmed.matches("\\d{13}")) {
			throw new LibraryException("일련번호 형식이 올바르지 않습니다. 숫자 13자리로 입력해 주세요. (예: 9788994638225)");
		}
		return trimmed;
	}

	public static String requireStudentId(String studentId) {
		String trimmed = requireText(studentId, "학번");
		if (!trimmed.matches("\\d{8}")) {
			throw new LibraryException("학번 형식이 올바르지 않습니다. 숫자 8자리로 입력해 주세요. (예: 20240001)");
		}
		return trimmed;
	}

	public static String requirePhone(String phone) {
		String trimmed = requireText(phone, "연락처");
		if (!trimmed.matches("[0-9-]{8,20}")) {
			throw new LibraryException("연락처 형식이 올바르지 않습니다. 숫자와 하이픈(-) 8~20자로 입력해 주세요. (예: 010-1234-5678)");
		}
		return trimmed;
	}

	public static String optionalEmail(String email) {
		if (email == null || email.isBlank()) {
			return "";
		}
		String trimmed = requireText(email, "이메일");
		if (!trimmed.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new LibraryException("이메일 형식이 올바르지 않습니다. (예: user@example.com)");
		}
		return trimmed;
	}
}
