package library.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import library.exception.LibraryException;

class LoanTest {

	private final LocalDate loanedAt = LocalDate.of(2026, 12, 1);
	private final LocalDate dueDate = LocalDate.of(2026, 12, 15);
	private Loan loan;

	@BeforeEach
	void setUp() {
		loan = new Loan(1, 1, 1, loanedAt, dueDate, null);
	}

	@Test
	@DisplayName("반납 예정일 당일까지는 연체가 아니다")
	void notOverdueOnDueDate() {
		assertFalse(loan.isOverdue(dueDate));
		assertEquals(0, loan.getOverdueDays(dueDate));
		assertEquals("대여 중", loan.getStatusLabel(dueDate));
	}

	@Test
	@DisplayName("반납 예정일이 3일 지나면 연체 3일")
	void overdue() {
		LocalDate today = LocalDate.of(2026, 12, 18);
		assertTrue(loan.isOverdue(today));
		assertEquals(3, loan.getOverdueDays(today));
		assertEquals("연체 (3일)", loan.getStatusLabel(today));
	}

	@Test
	@DisplayName("늦게 반납한 기록은 오늘 날짜와 상관없이 반납일 기준으로 연체 일수를 센다")
	void returnedLate() {
		loan.returnBook(LocalDate.of(2026, 12, 17));
		LocalDate muchLater = LocalDate.of(2027, 1, 31);
		assertEquals(2, loan.getOverdueDays(muchLater));
		assertEquals("반납 완료 (연체 2일)", loan.getStatusLabel(muchLater));
	}

	@Test
	@DisplayName("이미 반납한 기록을 다시 반납하면 예외")
	void returnTwice() {
		loan.returnBook(LocalDate.of(2026, 12, 10));
		assertThrows(LibraryException.class, () -> loan.returnBook(LocalDate.of(2026, 12, 11)));
	}

	@Test
	@DisplayName("반납 예정일이 대여일보다 빠르면 기록을 만들 수 없다")
	void dueDateBeforeLoanDate() {
		assertThrows(LibraryException.class,
			() -> new Loan(2, 1, 1, loanedAt, loanedAt.minusDays(1), null));
	}
}
