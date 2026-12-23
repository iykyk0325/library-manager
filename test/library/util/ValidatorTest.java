package library.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import library.exception.LibraryException;

class ValidatorTest {

	@Test
	@DisplayName("일련번호는 숫자 13자리면 통과하고 앞뒤 공백은 지운다")
	void serialNumberValid() {
		assertEquals("9788994638225", Validator.requireSerialNumber(" 9788994638225 "));
	}

	@Test
	@DisplayName("일련번호가 12자리이거나 문자가 섞이면 예외")
	void serialNumberInvalid() {
		assertThrows(LibraryException.class, () -> Validator.requireSerialNumber("978899463822"));
		assertThrows(LibraryException.class, () -> Validator.requireSerialNumber("97889946382AB"));
	}

	@Test
	@DisplayName("학번은 숫자 8자리만 가능")
	void studentId() {
		assertEquals("20240001", Validator.requireStudentId("20240001"));
		assertThrows(LibraryException.class, () -> Validator.requireStudentId("2024001"));
		assertThrows(LibraryException.class, () -> Validator.requireStudentId("2024-001"));
	}

	@Test
	@DisplayName("빈 값과 쉼표가 들어간 값은 입력할 수 없다 (CSV 저장 때문)")
	void requireText() {
		assertThrows(LibraryException.class, () -> Validator.requireText("   ", "제목"));
		LibraryException e = assertThrows(LibraryException.class, () -> Validator.requireText("가,나", "제목"));
		assertEquals("제목에는 쉼표(,)를 사용할 수 없습니다.", e.getMessage());
	}

	@Test
	@DisplayName("이메일은 비워 둘 수 있지만, 입력했다면 형식이 맞아야 한다")
	void email() {
		assertEquals("", Validator.optionalEmail(""));
		assertEquals("a@b.com", Validator.optionalEmail("a@b.com"));
		assertThrows(LibraryException.class, () -> Validator.optionalEmail("abc.com"));
	}
}
