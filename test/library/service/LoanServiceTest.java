package library.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import library.exception.LibraryException;
import library.model.Book;
import library.model.BookCategory;
import library.model.Loan;
import library.model.User;
import library.repository.BookRepository;
import library.repository.LoanRepository;
import library.repository.UserRepository;
import library.storage.CsvFileStore;
import library.storage.mapper.BookCsvMapper;
import library.storage.mapper.LoanCsvMapper;
import library.storage.mapper.UserCsvMapper;

class LoanServiceTest {

	@TempDir
	Path tempDir;

	private BookService bookService;
	private LoanService loanService;
	private User minsu;
	private User seoyeon;
	private Book book;

	@BeforeEach
	void setUp() {
		BookRepository bookRepository = new BookRepository(
			new CsvFileStore<>(tempDir.resolve("books.csv"), new BookCsvMapper()));
		UserRepository userRepository = new UserRepository(
			new CsvFileStore<>(tempDir.resolve("users.csv"), new UserCsvMapper()));
		LoanRepository loanRepository = new LoanRepository(
			new CsvFileStore<>(tempDir.resolve("loans.csv"), new LoanCsvMapper()));

		bookService = new BookService(bookRepository);
		UserService userService = new UserService(userRepository, loanRepository);
		loanService = new LoanService(bookRepository, loanRepository);

		minsu = userService.registerUser("20240001", "김민수", "010-1234-5678", "");
		seoyeon = userService.registerUser("20240002", "이서연", "010-2345-6789", "");
		book = bookService.registerBook("9788994638225", "채식주의자", "한강", BookCategory.NOVEL_POETRY);
	}

	@Test
	@DisplayName("대여하면 도서가 대여 중이 되고, 반납 예정일은 오늘 + 대여 기간")
	void loanBook() {
		Loan loan = loanService.loanBook(minsu, book, 7);

		assertFalse(book.isAvailable());
		assertEquals(LocalDate.now().plusDays(7), loan.getDueDate());
		assertEquals(1, loanService.getActiveLoansByUser(minsu).size());
	}

	@Test
	@DisplayName("대여 기간은 1~14일만 가능")
	void loanDaysRange() {
		assertThrows(LibraryException.class, () -> loanService.loanBook(minsu, book, 0));
		assertThrows(LibraryException.class, () -> loanService.loanBook(minsu, book, 15));
		assertTrue(book.isAvailable()); // 실패했으므로 상태가 바뀌면 안 된다
	}

	@Test
	@DisplayName("이미 대여 중인 도서는 다른 사람이 빌릴 수 없다")
	void loanAlreadyLoanedBook() {
		loanService.loanBook(minsu, book, 14);
		assertThrows(LibraryException.class, () -> loanService.loanBook(seoyeon, book, 14));
	}

	@Test
	@DisplayName("한 사람은 최대 5권까지만 빌릴 수 있다")
	void maxLoans() {
		for (int i = 1; i <= 5; i++) {
			Book b = bookService.registerBook("", "책" + i, "작가", BookCategory.ESSAY);
			loanService.loanBook(minsu, b, 14);
		}
		assertThrows(LibraryException.class, () -> loanService.loanBook(minsu, book, 14));
	}

	@Test
	@DisplayName("반납하면 반납일이 기록되고 도서는 다시 대여 가능")
	void returnBook() {
		loanService.loanBook(minsu, book, 14);
		Loan loan = loanService.returnBook(minsu, book);

		assertEquals(LocalDate.now(), loan.getReturnedAt());
		assertTrue(book.isAvailable());
		assertEquals(0, loanService.getActiveLoans().size());
	}

	@Test
	@DisplayName("다른 사람이 빌린 도서는 반납할 수 없다")
	void returnOtherUsersBook() {
		loanService.loanBook(minsu, book, 14);
		LibraryException e = assertThrows(LibraryException.class, () -> loanService.returnBook(seoyeon, book));
		assertEquals("이서연(20240002)님이 대여한 도서가 아닙니다: 채식주의자(9788994638225)", e.getMessage());
		assertFalse(book.isAvailable());
	}

	@Test
	@DisplayName("빌리지 않은 도서를 반납하면 예외")
	void returnNotLoanedBook() {
		assertThrows(LibraryException.class, () -> loanService.returnBook(minsu, book));
	}

	@Test
	@DisplayName("오늘 빌린 도서는 연체 목록에 나오지 않는다")
	void noOverdueForNewLoan() {
		loanService.loanBook(minsu, book, 1);
		assertEquals(0, loanService.getOverdueLoans().size());
	}
}
