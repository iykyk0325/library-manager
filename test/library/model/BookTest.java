package library.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import library.exception.LibraryException;

class BookTest {

	private Book book;

	@BeforeEach
	void setUp() {
		book = new Book(1, "9788994638225", "채식주의자", "한강", BookCategory.NOVEL_POETRY, true);
	}

	@Test
	@DisplayName("대여하면 대여 중, 반납하면 다시 대여 가능 상태가 된다")
	void loanAndReturn() {
		book.markAsLoaned();
		assertFalse(book.isAvailable());
		assertEquals("대여 중", book.getStatusLabel());

		book.markAsReturned();
		assertTrue(book.isAvailable());
	}

	@Test
	@DisplayName("이미 대여 중인 도서를 또 대여하면 예외")
	void loanTwice() {
		book.markAsLoaned();
		assertThrows(LibraryException.class, () -> book.markAsLoaned());
	}

	@Test
	@DisplayName("대여 중이 아닌 도서를 반납하면 예외")
	void returnAvailableBook() {
		assertThrows(LibraryException.class, () -> book.markAsReturned());
	}

	@Test
	@DisplayName("제목을 빈 값으로 수정하면 예외가 나고, 기존 정보는 그대로 남는다")
	void updateWithBlankTitle() {
		assertThrows(LibraryException.class, () -> book.updateInfo("", "한강", BookCategory.ESSAY));
		assertEquals("채식주의자", book.getTitle());
		assertEquals(BookCategory.NOVEL_POETRY, book.getCategory());
	}

	@Test
	@DisplayName("표시용 문자열은 제목(일련번호) 형태")
	void label() {
		assertEquals("채식주의자(9788994638225)", book.getLabel());
	}
}
