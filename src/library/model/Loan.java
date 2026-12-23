package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import library.exception.LibraryException;

/**
 * 대여 기록 한 건을 나타내는 클래스.
 * 이용자와 도서는 내부 id(userId, bookId)로 연결한다.
 * 반납하지 않은 기록은 returnedAt이 null이다.
 */
public class Loan {

	private final int id;
	private final int userId;
	private final int bookId;
	private final LocalDate loanedAt;
	private final LocalDate dueDate;
	private LocalDate returnedAt;

	public Loan(int id, int userId, int bookId, LocalDate loanedAt, LocalDate dueDate, LocalDate returnedAt) {
		if (dueDate.isBefore(loanedAt)) {
			throw new LibraryException("반납 예정일은 대여일보다 빠를 수 없습니다.");
		}
		if (returnedAt != null && returnedAt.isBefore(loanedAt)) {
			throw new LibraryException("반납일은 대여일보다 빠를 수 없습니다.");
		}
		this.id = id;
		this.userId = userId;
		this.bookId = bookId;
		this.loanedAt = loanedAt;
		this.dueDate = dueDate;
		this.returnedAt = returnedAt;
	}

	public int getId() {
		return id;
	}

	public int getUserId() {
		return userId;
	}

	public int getBookId() {
		return bookId;
	}

	public LocalDate getLoanedAt() {
		return loanedAt;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public LocalDate getReturnedAt() {
		return returnedAt;
	}

	public boolean isReturned() {
		return returnedAt != null;
	}

	/**
	 * 연체 일수를 계산한다.
	 * 반납한 기록은 반납일 기준, 반납하지 않은 기록은 today 기준으로 계산한다.
	 */
	public long getOverdueDays(LocalDate today) {
		LocalDate baseDate = today;
		if (returnedAt != null) {
			baseDate = returnedAt;
		}
		if (baseDate.isAfter(dueDate)) {
			return ChronoUnit.DAYS.between(dueDate, baseDate);
		}
		return 0;
	}

	public boolean isOverdue(LocalDate today) {
		return getOverdueDays(today) > 0;
	}

	public void returnBook(LocalDate returnDate) {
		if (isReturned()) {
			throw new LibraryException("이미 반납 처리된 대여 기록입니다.");
		}
		if (returnDate.isBefore(loanedAt)) {
			throw new LibraryException("반납일은 대여일보다 빠를 수 없습니다.");
		}
		returnedAt = returnDate;
	}

	public String getStatusLabel(LocalDate today) {
		long overdueDays = getOverdueDays(today);
		if (isReturned()) {
			if (overdueDays > 0) {
				return "반납 완료 (연체 " + overdueDays + "일)";
			}
			return "반납 완료";
		}
		if (overdueDays > 0) {
			return "연체 (" + overdueDays + "일)";
		}
		return "대여 중";
	}
}
