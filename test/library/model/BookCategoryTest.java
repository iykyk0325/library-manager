package library.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import library.exception.LibraryException;

class BookCategoryTest {

	@Test
	@DisplayName("번호로 카테고리 찾기 (1번 = 소설/시, 9번 = 경제/경영)")
	void fromNumber() {
		assertEquals(BookCategory.NOVEL_POETRY, BookCategory.fromInput("1"));
		assertEquals(BookCategory.ECONOMY_MANAGEMENT, BookCategory.fromInput("9"));
	}

	@Test
	@DisplayName("이름으로 카테고리 찾기")
	void fromName() {
		assertEquals(BookCategory.HUMANITIES, BookCategory.fromInput("인문"));
	}

	@Test
	@DisplayName("범위를 벗어난 번호나 없는 이름은 예외")
	void invalidInput() {
		assertThrows(LibraryException.class, () -> BookCategory.fromInput("0"));
		assertThrows(LibraryException.class, () -> BookCategory.fromInput("10"));
		assertThrows(LibraryException.class, () -> BookCategory.fromInput("만화"));
		assertThrows(LibraryException.class, () -> BookCategory.fromInput(""));
	}
}
