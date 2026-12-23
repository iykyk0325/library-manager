package library.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import library.exception.LibraryException;
import library.model.Book;
import library.model.BookCategory;
import library.repository.BookRepository;
import library.storage.CsvFileStore;
import library.storage.mapper.BookCsvMapper;

class BookServiceTest {

	@TempDir
	Path tempDir;

	private BookService bookService;

	@BeforeEach
	void setUp() {
		// 빈 임시 폴더에서 시작하므로 매 테스트마다 도서가 0권인 상태
		BookRepository bookRepository = new BookRepository(
			new CsvFileStore<>(tempDir.resolve("books.csv"), new BookCsvMapper()));
		bookService = new BookService(bookRepository);

		bookService.registerBook("9788994638225", "채식주의자", "한강", BookCategory.NOVEL_POETRY);
		bookService.registerBook("9788983711892", "코스모스", "칼 세이건", BookCategory.SCIENCE);
	}

	@Test
	@DisplayName("일련번호를 비워 두면 9788900000001부터 자동으로 붙는다")
	void autoSerialNumber() {
		Book first = bookService.registerBook("", "새 책", "작가", BookCategory.ESSAY);
		Book second = bookService.registerBook(" ", "새 책 2", "작가", BookCategory.ESSAY);
		assertEquals("9788900000001", first.getSerialNumber());
		assertEquals("9788900000002", second.getSerialNumber());
	}

	@Test
	@DisplayName("같은 일련번호로 두 번 등록하면 예외")
	void duplicateSerialNumber() {
		assertThrows(LibraryException.class,
			() -> bookService.registerBook("9788994638225", "다른 책", "다른 작가", BookCategory.ESSAY));
		assertEquals(2, bookService.getAllBooks().size());
	}

	@Test
	@DisplayName("없는 일련번호로 조회하면 예외")
	void bookNotFound() {
		LibraryException e = assertThrows(LibraryException.class,
			() -> bookService.getBookBySerialNumber("9780000000000"));
		assertEquals("존재하지 않는 일련번호입니다: 9780000000000", e.getMessage());
	}

	@Test
	@DisplayName("키워드 검색은 제목·저자에서 찾고, 카테고리 이름으로는 찾지 않는다")
	void searchByKeyword() {
		assertEquals(1, bookService.searchBooks("칼 세이").size());
		assertEquals(0, bookService.searchBooks("과학").size());
	}

	@Test
	@DisplayName("카테고리 검색")
	void searchByCategory() {
		List<Book> result = bookService.searchBooksByCategory(BookCategory.SCIENCE);
		assertEquals(1, result.size());
		assertEquals("코스모스", result.get(0).getTitle());
	}

	@Test
	@DisplayName("도서 정보 수정 후 다시 조회하면 바뀐 값이 나온다")
	void updateBook() {
		Book book = bookService.getBookBySerialNumber("9788983711892");
		bookService.updateBook(book, "코스모스 (특별판)", "칼 세이건", BookCategory.SCIENCE);
		assertEquals("코스모스 (특별판)", bookService.getBookBySerialNumber("9788983711892").getTitle());
	}

	@Test
	@DisplayName("대여 중인 도서는 삭제할 수 없고, 대여 가능한 도서는 삭제된다")
	void deleteBook() {
		Book loaned = bookService.getBookBySerialNumber("9788983711892");
		loaned.markAsLoaned();
		assertThrows(LibraryException.class, () -> bookService.deleteBook(loaned));

		Book available = bookService.getBookBySerialNumber("9788994638225");
		bookService.deleteBook(available);
		assertEquals(1, bookService.getAllBooks().size());
	}
}
