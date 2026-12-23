package library.controller;

import java.util.List;

import library.model.Book;
import library.model.BookCategory;
import library.model.Loan;
import library.model.User;
import library.service.BookService;
import library.service.LoanService;
import library.service.UserService;
import library.view.InputView;
import library.view.OutputView;

/**
 * [도서 관리] 메뉴: 등록, 목록, 상세 조회, 검색, 수정, 삭제
 */
public class BookController extends BaseController {

	private final BookService bookService;
	private final UserService userService;
	private final LoanService loanService;

	public BookController(BookService bookService, UserService userService, LoanService loanService,
		InputView inputView, OutputView outputView) {
		super(inputView, outputView);
		this.bookService = bookService;
		this.userService = userService;
		this.loanService = loanService;
	}

	@Override
	public void run() {
		while (true) {
			outputView.printBookMenu();
			String choice = inputView.readLine("메뉴 선택 > ");
			if (choice == null || choice.trim().equals("0")) {
				return;
			}
			try {
				switch (choice.trim()) {
					case "1":
						registerBook();
						break;
					case "2":
						listAllBooks();
						break;
					case "3":
						showBookDetail();
						break;
					case "4":
						searchBooks();
						break;
					case "5":
						updateBook();
						break;
					case "6":
						deleteBook();
						break;
					default:
						outputView.printGuide("올바른 메뉴 번호(0~6)를 입력해 주세요.");
				}
			} catch (RuntimeException e) {
				handleException(e);
			}
		}
	}

	private void registerBook() {
		outputView.printSectionTitle("도서 등록");
		String serialNumber = inputView.readLine("일련번호 (숫자 13자리, 예: 9788994638225, Enter: 자동 부여): ");
		if (serialNumber == null) {
			return;
		}
		String title = inputView.readLine("제목: ");
		if (title == null) {
			return;
		}
		String author = inputView.readLine("저자: ");
		if (author == null) {
			return;
		}
		outputView.printCategoryList();
		String categoryInput = inputView.readLine("카테고리 (번호 또는 이름): ");
		if (categoryInput == null) {
			return;
		}
		BookCategory category = BookCategory.fromInput(categoryInput);

		Book book = bookService.registerBook(serialNumber, title, author, category);
		outputView.printSuccess("도서가 등록되었습니다: " + book);
	}

	private void listAllBooks() {
		outputView.printSectionTitle("전체 도서 목록");
		outputView.printBookList(bookService.getAllBooks());
	}

	private void showBookDetail() {
		outputView.printSectionTitle("도서 상세 조회");
		String serialNumber = readSerialNumber("일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);
		Loan activeLoan = loanService.getActiveLoanByBook(book);
		User borrower = null;
		if (activeLoan != null) {
			borrower = userService.findUserById(activeLoan.getUserId());
		}
		int totalLoans = loanService.getLoansByBook(book).size();
		outputView.printBookDetail(book, activeLoan, borrower, totalLoans, loanService.today());
	}

	private void searchBooks() {
		outputView.printSectionTitle("도서 검색");
		outputView.printBookSearchModeMenu();
		String mode = inputView.readLine("검색 방식 선택 > ");
		if (mode == null) {
			return;
		}

		List<Book> results;
		if (mode.trim().equals("1")) {
			String keyword = inputView.readLine("검색어 (일련번호 / 제목 / 저자): ");
			if (keyword == null) {
				return;
			}
			results = bookService.searchBooks(keyword);
		} else if (mode.trim().equals("2")) {
			outputView.printCategoryList();
			String categoryInput = inputView.readLine("카테고리 (번호 또는 이름): ");
			if (categoryInput == null) {
				return;
			}
			results = bookService.searchBooksByCategory(BookCategory.fromInput(categoryInput));
		} else {
			outputView.printGuide("올바른 검색 방식 번호(1~2)를 입력해 주세요.");
			return;
		}
		outputView.printSearchResultHeader(results.size());
		outputView.printBookList(results);
	}

	private void updateBook() {
		outputView.printSectionTitle("도서 정보 수정");
		String serialNumber = readSerialNumber("수정할 도서의 일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);
		outputView.printCurrentInfoForUpdate(book, null);

		String title = inputView.readLine("새 제목 [" + book.getTitle() + "]: ");
		if (title == null) {
			return;
		}
		String author = inputView.readLine("새 저자 [" + book.getAuthor() + "]: ");
		if (author == null) {
			return;
		}
		outputView.printCategoryList();
		String categoryInput = inputView.readLine("새 카테고리 [" + book.getCategory().getDisplayName() + "] (번호 또는 이름): ");
		if (categoryInput == null) {
			return;
		}

		// Enter만 누른 항목은 기존 값을 그대로 쓴다.
		if (title.isBlank()) {
			title = book.getTitle();
		}
		if (author.isBlank()) {
			author = book.getAuthor();
		}
		BookCategory category = book.getCategory();
		if (!categoryInput.isBlank()) {
			category = BookCategory.fromInput(categoryInput);
		}

		bookService.updateBook(book, title, author, category);
		outputView.printSuccess("도서 정보가 수정되었습니다: " + book);
	}

	private void deleteBook() {
		outputView.printSectionTitle("도서 삭제");
		String serialNumber = readSerialNumber("삭제할 도서의 일련번호: ");
		if (serialNumber == null) {
			return;
		}
		Book book = bookService.getBookBySerialNumber(serialNumber);
		outputView.printDeleteTarget(book);
		if (!inputView.readConfirmation("정말 삭제하시겠습니까? (y/N): ")) {
			outputView.printCancel("도서 삭제를 취소했습니다.");
			return;
		}
		bookService.deleteBook(book);
		outputView.printSuccess("도서가 삭제되었습니다: " + book);
	}
}
