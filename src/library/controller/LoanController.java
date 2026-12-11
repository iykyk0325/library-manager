package library.controller;

import java.util.List;

import library.exception.LibraryException;
import library.model.Book;
import library.model.Loan;
import library.model.User;
import library.service.BookService;
import library.service.LoanService;
import library.service.UserService;
import library.view.InputView;
import library.view.OutputView;

/**
 * [대여·반납 관리] 메뉴: 대여, 반납, 현황, 이력, 연체 조회
 */
public class LoanController extends BaseController {

	private final LoanService loanService;
	private final UserService userService;
	private final BookService bookService;

	public LoanController(LoanService loanService, UserService userService, BookService bookService,
		InputView inputView, OutputView outputView) {
		super(inputView, outputView);
		this.loanService = loanService;
		this.userService = userService;
		this.bookService = bookService;
	}

	@Override
	public void run() {
		while (true) {
			outputView.printLoanMenu();
			String choice = inputView.readLine("메뉴 선택 > ");
			if (choice == null || choice.trim().equals("0")) {
				return;
			}
			try {
				switch (choice.trim()) {
					case "1":
						loanBook();
						break;
					case "2":
						returnBook();
						break;
					case "3":
						outputView.printSectionTitle("현재 대여 중 목록");
						printLoanList(loanService.getActiveLoans());
						break;
					case "4":
						outputView.printSectionTitle("전체 대여·반납 이력");
						printLoanList(loanService.getAllLoans());
						break;
					case "5":
						listLoansByUser();
						break;
					case "6":
						listLoansByBook();
						break;
					case "7":
						listOverdueLoans();
						break;
					default:
						outputView.printGuide("올바른 메뉴 번호(0~7)를 입력해 주세요.");
				}
			} catch (RuntimeException e) {
				handleException(e);
			}
		}
	}

	private void loanBook() {
		outputView.printSectionTitle("도서 대여");
		String studentId = readStudentId("학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);

		String serialNumber = readSerialNumber("대여할 도서의 일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);

		String daysInput = inputView.readLine("대여 기간 (" + LoanService.MIN_LOAN_DAYS + "~"
			+ LoanService.MAX_LOAN_DAYS + "일, Enter: " + LoanService.DEFAULT_LOAN_DAYS + "일): ");
		if (daysInput == null) {
			return;
		}
		int loanDays = LoanService.DEFAULT_LOAN_DAYS;
		if (!daysInput.isBlank()) {
			try {
				loanDays = Integer.parseInt(daysInput.trim());
			} catch (NumberFormatException e) {
				throw new LibraryException("대여 기간은 " + LoanService.MIN_LOAN_DAYS + "~"
					+ LoanService.MAX_LOAN_DAYS + "일 사이로 입력해 주세요.");
			}
		}

		Loan loan = loanService.loanBook(user, book, loanDays);
		outputView.printLoanCompleted(loan, user, book);
	}

	private void returnBook() {
		outputView.printSectionTitle("도서 반납");
		String studentId = readStudentId("학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);

		List<Loan> activeLoans = loanService.getActiveLoansByUser(user);
		if (activeLoans.isEmpty()) {
			outputView.printNoActiveLoans(user);
			return;
		}
		outputView.printUserActiveLoansHeader(user, activeLoans.size());
		printLoanList(activeLoans);

		String serialNumber = readSerialNumber("반납할 도서의 일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);
		Loan loan = loanService.returnBook(user, book);
		outputView.printReturnCompleted(loan, book);
	}

	private void listLoansByUser() {
		outputView.printSectionTitle("이용자별 대여 이력");
		String studentId = readStudentId("학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);
		List<Loan> loans = loanService.getLoansByUser(user);
		outputView.printUserLoansHeader(user, loans.size());
		printLoanList(loans);
	}

	private void listLoansByBook() {
		outputView.printSectionTitle("도서별 대여 이력");
		String serialNumber = readSerialNumber("일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);
		List<Loan> loans = loanService.getLoansByBook(book);
		outputView.printBookLoansHeader(book, loans.size());
		printLoanList(loans);
	}

	private void listOverdueLoans() {
		outputView.printSectionTitle("연체 도서 목록");
		outputView.printOverdueHeader(loanService.today());
		List<Loan> overdueLoans = loanService.getOverdueLoans();
		if (overdueLoans.isEmpty()) {
			outputView.printMessage("현재 연체 중인 도서가 없습니다.");
			return;
		}
		printLoanList(overdueLoans);
	}

	private void printLoanList(List<Loan> loans) {
		outputView.printLoanList(loans, toUserMap(userService.getAllUsers()),
			toBookMap(bookService.getAllBooks()), loanService.today());
	}
}
