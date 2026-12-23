package library.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import library.model.Book;
import library.model.BookCategory;
import library.model.Loan;
import library.model.User;
import library.service.LoanService;

/**
 * 콘솔에 메뉴, 목록, 결과 메시지를 출력하는 클래스.
 */
public class OutputView {

	private static final String LINE = "------------------------------------------------------------------------";

	public void printWelcome(LocalDate today, int bookCount, int userCount, int activeLoanCount) {
		System.out.println();
		System.out.println("========================================");
		System.out.println("         도서 대여 관리 프로그램");
		System.out.println("========================================");
		System.out.println("현재 기준일: " + today + " | 도서 " + bookCount + "권 | 이용자 " + userCount
			+ "명 | 대여 중 " + activeLoanCount + "건");
	}

	public void printExitMessage() {
		System.out.println("\n프로그램을 종료합니다. 모든 변경 사항은 CSV 파일에 저장되었습니다.");
	}

	public void printSectionTitle(String title) {
		System.out.println("\n[" + title + "]");
	}

	public void printMessage(String message) {
		System.out.println(message);
	}

	public void printSuccess(String message) {
		System.out.println("[완료] " + message);
	}

	public void printCancel(String message) {
		System.out.println("[취소] " + message);
	}

	public void printGuide(String message) {
		System.out.println("[안내] " + message);
	}

	public void printStorageError(String message) {
		System.out.println("[저장소 오류] " + message);
	}

	public void printUnexpectedError(String message) {
		System.out.println("[오류] 예기치 못한 문제가 발생했습니다: " + message);
	}

	public void printSearchResultHeader(int count) {
		System.out.println("\n검색 결과 (" + count + "건):");
	}

	public void printCurrentInfoForUpdate(Object current, String extraHint) {
		System.out.println("현재 정보: " + current);
		if (extraHint == null) {
			System.out.println("(변경하지 않을 항목은 Enter를 눌러 주세요.)");
		} else {
			System.out.println("(변경하지 않을 항목은 Enter를 눌러 주세요. " + extraHint + ")");
		}
	}

	public void printDeleteTarget(Object target) {
		System.out.println("삭제 대상: " + target);
	}

	public void printSerialNumberGuide() {
		System.out.println("[안내] 도서의 일련번호(숫자 13자리)를 입력해 주세요.");
		System.out.println("       예) 9788994638225");
		System.out.println("       일련번호는 '도서 관리 > 2. 전체 도서 목록 조회'에서 확인할 수 있습니다.");
	}

	public void printStudentIdGuide() {
		System.out.println("[안내] 이용자의 학번(숫자 8자리)을 입력해 주세요.");
		System.out.println("       예) 20240001");
		System.out.println("       학번은 '이용자 관리 > 2. 전체 이용자 목록 조회'에서 확인할 수 있습니다.");
	}

	public void printMainMenu() {
		System.out.println();
		System.out.println("-------------- [메인 메뉴] --------------");
		System.out.println("1. 도서 관리 (등록 / 조회 / 검색 / 수정 / 삭제)");
		System.out.println("2. 이용자 관리 (등록 / 조회 / 검색 / 수정 / 삭제)");
		System.out.println("3. 대여·반납 관리 (대여 / 반납 / 이력 / 연체)");
		System.out.println("0. 종료");
		System.out.println("----------------------------------------");
	}

	public void printBookMenu() {
		System.out.println();
		System.out.println("-------------- [도서 관리] --------------");
		System.out.println("1. 도서 등록");
		System.out.println("2. 전체 도서 목록 조회");
		System.out.println("3. 도서 상세 조회");
		System.out.println("4. 도서 검색");
		System.out.println("5. 도서 정보 수정");
		System.out.println("6. 도서 삭제");
		System.out.println("0. 이전 메뉴");
		System.out.println("----------------------------------------");
	}

	public void printUserMenu() {
		System.out.println();
		System.out.println("------------- [이용자 관리] -------------");
		System.out.println("1. 이용자 등록");
		System.out.println("2. 전체 이용자 목록 조회");
		System.out.println("3. 이용자 상세 조회");
		System.out.println("4. 이용자 검색");
		System.out.println("5. 이용자 정보 수정");
		System.out.println("6. 이용자 삭제");
		System.out.println("0. 이전 메뉴");
		System.out.println("----------------------------------------");
	}

	public void printLoanMenu() {
		System.out.println();
		System.out.println("------------ [대여·반납 관리] ------------");
		System.out.println("1. 도서 대여");
		System.out.println("2. 도서 반납");
		System.out.println("3. 현재 대여 중 목록 조회");
		System.out.println("4. 전체 대여·반납 이력 조회");
		System.out.println("5. 이용자별 대여 이력 조회");
		System.out.println("6. 도서별 대여 이력 조회");
		System.out.println("7. 연체 도서 목록 조회");
		System.out.println("0. 이전 메뉴");
		System.out.println("----------------------------------------");
	}

	public void printBookSearchModeMenu() {
		System.out.println("검색 방식:");
		System.out.println("1. 키워드 검색 (일련번호 / 제목 / 저자)");
		System.out.println("2. 카테고리 검색");
	}

	public void printCategoryList() {
		System.out.println("카테고리 목록:");
		BookCategory[] categories = BookCategory.values();
		for (int i = 0; i < categories.length; i++) {
			System.out.println("  " + (i + 1) + ". " + categories[i].getDisplayName());
		}
	}

	public void printBookList(List<Book> books) {
		if (books.isEmpty()) {
			System.out.println("조회된 도서가 없습니다.");
			return;
		}
		System.out.println(LINE);
		for (Book book : books) {
			System.out.println("  " + book);
		}
		System.out.println(LINE);
		System.out.println("총 " + books.size() + "권");
	}

	public void printBookDetail(Book book, Loan activeLoan, User borrower, int totalLoans, LocalDate today) {
		System.out.println("----------------------------------------");
		System.out.println("일련번호  : " + book.getSerialNumber());
		System.out.println("제목      : " + book.getTitle());
		System.out.println("저자      : " + book.getAuthor());
		System.out.println("카테고리  : " + book.getCategory().getDisplayName());
		System.out.println("대여 상태 : " + book.getStatusLabel());
		if (activeLoan != null) {
			System.out.println("현재 대여 : " + userLabel(borrower)
				+ " | 반납 예정일: " + activeLoan.getDueDate()
				+ " (" + activeLoan.getStatusLabel(today) + ")");
		}
		System.out.println("누적 대여 : " + totalLoans + "건");
		System.out.println("----------------------------------------");
	}

	public void printUserList(List<User> users, Map<Integer, Integer> activeLoanCounts) {
		if (users.isEmpty()) {
			System.out.println("조회된 이용자가 없습니다.");
			return;
		}
		System.out.println(LINE);
		for (User user : users) {
			System.out.println("  " + user + " | 대여 중: " + activeLoanCounts.get(user.getId()) + "권");
		}
		System.out.println(LINE);
		System.out.println("총 " + users.size() + "명");
	}

	public void printUserDetail(User user, List<Loan> activeLoans, int totalLoans,
		Map<Integer, User> userMap, Map<Integer, Book> bookMap, LocalDate today) {
		System.out.println("----------------------------------------");
		System.out.println("학번        : " + user.getStudentId());
		System.out.println("이름        : " + user.getName());
		System.out.println("연락처      : " + user.getPhone());
		System.out.println("이메일      : " + (user.getEmail().isEmpty() ? "-" : user.getEmail()));
		System.out.println("대여 현황   : 현재 " + activeLoans.size() + "권 대여 중 (최대 "
			+ LoanService.MAX_LOANS_PER_USER + "권) / 누적 " + totalLoans + "건");
		if (!activeLoans.isEmpty()) {
			System.out.println("대여 중인 도서:");
			printLoanList(activeLoans, userMap, bookMap, today);
		}
		System.out.println("----------------------------------------");
	}

	public void printLoanCompleted(Loan loan, User user, Book book) {
		System.out.println("[완료] 도서가 대여되었습니다: " + user.getLabel() + " → " + book.getLabel()
			+ " (반납 예정일: " + loan.getDueDate() + ")");
	}

	public void printReturnCompleted(Loan loan, Book book) {
		long overdueDays = loan.getOverdueDays(loan.getReturnedAt());
		if (overdueDays > 0) {
			System.out.println("[완료] 도서가 반납되었습니다: " + book.getLabel()
				+ " (반납일: " + loan.getReturnedAt() + ", 연체 " + overdueDays + "일)");
		} else {
			System.out.println("[완료] 도서가 반납되었습니다: " + book.getLabel()
				+ " (반납일: " + loan.getReturnedAt() + ")");
		}
	}

	public void printUserLoansHeader(User user, int count) {
		System.out.println("\n" + user.getLabel() + "님의 대여 이력 (" + count + "건):");
	}

	public void printUserActiveLoansHeader(User user, int count) {
		System.out.println("\n" + user.getLabel() + "님이 대여 중인 도서 (" + count + "건):");
	}

	public void printNoActiveLoans(User user) {
		System.out.println(user.getLabel() + "님이 대여 중인 도서가 없습니다.");
	}

	public void printBookLoansHeader(Book book, int count) {
		System.out.println("\n" + book.getLabel() + " 도서의 대여 이력 (" + count + "건, 현재 상태: "
			+ book.getStatusLabel() + "):");
	}

	public void printOverdueHeader(LocalDate today) {
		System.out.println("기준일: " + today);
	}

	public void printLoanList(List<Loan> loans, Map<Integer, User> userMap, Map<Integer, Book> bookMap,
		LocalDate today) {
		if (loans.isEmpty()) {
			System.out.println("조회된 대여 기록이 없습니다.");
			return;
		}
		System.out.println(LINE);
		for (Loan loan : loans) {
			String returnedText = "-";
			if (loan.getReturnedAt() != null) {
				returnedText = loan.getReturnedAt().toString();
			}
			System.out.println("  이용자: " + userLabel(userMap.get(loan.getUserId()))
				+ " | 도서: " + bookLabel(bookMap.get(loan.getBookId()))
				+ " | 대여일: " + loan.getLoanedAt()
				+ " | 반납 예정일: " + loan.getDueDate()
				+ " | 반납일: " + returnedText
				+ " | 상태: " + loan.getStatusLabel(today));
		}
		System.out.println(LINE);
		System.out.println("총 " + loans.size() + "건");
	}

	// 삭제된 이용자·도서의 기록도 목록에 남아 있으므로 null을 따로 처리한다.
	private String userLabel(User user) {
		if (user == null) {
			return "(삭제된 이용자)";
		}
		return user.getLabel();
	}

	private String bookLabel(Book book) {
		if (book == null) {
			return "(삭제된 도서)";
		}
		return book.getLabel();
	}
}
