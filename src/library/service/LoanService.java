package library.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Loan;
import library.model.User;
import library.repository.BookRepository;
import library.repository.LoanRepository;

/**
 * 도서 대여, 반납, 대여 기록 조회 기능을 담당한다.
 */
public class LoanService {

	public static final int MAX_LOANS_PER_USER = 5;
	public static final int MIN_LOAN_DAYS = 1;
	public static final int MAX_LOAN_DAYS = 14;
	public static final int DEFAULT_LOAN_DAYS = 14;

	private final BookRepository bookRepository;
	private final LoanRepository loanRepository;

	public LoanService(BookRepository bookRepository, LoanRepository loanRepository) {
		this.bookRepository = bookRepository;
		this.loanRepository = loanRepository;
	}

	public LocalDate today() {
		return LocalDate.now();
	}

	public Loan loanBook(User user, Book book, int loanDays) {
		if (loanDays < MIN_LOAN_DAYS || loanDays > MAX_LOAN_DAYS) {
			throw new LibraryException(
				"대여 기간은 " + MIN_LOAN_DAYS + "~" + MAX_LOAN_DAYS + "일 사이로 입력해 주세요.");
		}
		if (!book.isAvailable()) {
			throw new LibraryException("이미 대여 중인 도서입니다: " + book.getLabel());
		}
		if (loanRepository.findActiveByUserId(user.getId()).size() >= MAX_LOANS_PER_USER) {
			throw new LibraryException(
				user.getLabel() + "님은 이미 최대 대여 권수(" + MAX_LOANS_PER_USER + "권)만큼 대여 중입니다.");
		}

		LocalDate loanedAt = today();
		Loan loan = new Loan(loanRepository.nextId(), user.getId(), book.getId(),
			loanedAt, loanedAt.plusDays(loanDays), null);

		book.markAsLoaned();
		bookRepository.update(book);
		loanRepository.add(loan);
		return loan;
	}

	public Loan returnBook(User user, Book book) {
		Loan loan = loanRepository.findActiveByBookId(book.getId());
		if (loan == null) {
			throw new LibraryException("대여 중이 아닌 도서입니다: " + book.getLabel());
		}
		if (loan.getUserId() != user.getId()) {
			throw new LibraryException(user.getLabel() + "님이 대여한 도서가 아닙니다: " + book.getLabel());
		}

		loan.returnBook(today());
		book.markAsReturned();
		loanRepository.update(loan);
		bookRepository.update(book);
		return loan;
	}

	public List<Loan> getAllLoans() {
		return loanRepository.findAll();
	}

	public List<Loan> getActiveLoans() {
		return loanRepository.findActive();
	}

	public List<Loan> getLoansByUser(User user) {
		return loanRepository.findByUserId(user.getId());
	}

	public List<Loan> getActiveLoansByUser(User user) {
		return loanRepository.findActiveByUserId(user.getId());
	}

	public List<Loan> getLoansByBook(Book book) {
		return loanRepository.findByBookId(book.getId());
	}

	public Loan getActiveLoanByBook(Book book) {
		return loanRepository.findActiveByBookId(book.getId());
	}

	public List<Loan> getOverdueLoans() {
		List<Loan> result = new ArrayList<>();
		for (Loan loan : loanRepository.findActive()) {
			if (loan.isOverdue(today())) {
				result.add(loan);
			}
		}
		return result;
	}
}
