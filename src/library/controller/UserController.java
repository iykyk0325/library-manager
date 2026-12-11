package library.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import library.model.Loan;
import library.model.User;
import library.service.BookService;
import library.service.LoanService;
import library.service.UserService;
import library.view.InputView;
import library.view.OutputView;

/**
 * [이용자 관리] 메뉴: 등록, 목록, 상세 조회, 검색, 수정, 삭제
 */
public class UserController extends BaseController {

	private final UserService userService;
	private final BookService bookService;
	private final LoanService loanService;

	public UserController(UserService userService, BookService bookService, LoanService loanService,
		InputView inputView, OutputView outputView) {
		super(inputView, outputView);
		this.userService = userService;
		this.bookService = bookService;
		this.loanService = loanService;
	}

	@Override
	public void run() {
		while (true) {
			outputView.printUserMenu();
			String choice = inputView.readLine("메뉴 선택 > ");
			if (choice == null || choice.trim().equals("0")) {
				return;
			}
			try {
				switch (choice.trim()) {
					case "1":
						registerUser();
						break;
					case "2":
						listAllUsers();
						break;
					case "3":
						showUserDetail();
						break;
					case "4":
						searchUsers();
						break;
					case "5":
						updateUser();
						break;
					case "6":
						deleteUser();
						break;
					default:
						outputView.printGuide("올바른 메뉴 번호(0~6)를 입력해 주세요.");
				}
			} catch (RuntimeException e) {
				handleException(e);
			}
		}
	}

	private void registerUser() {
		outputView.printSectionTitle("이용자 등록");
		String studentId = inputView.readLine("학번 (숫자 8자리, 예: 20240004): ");
		if (studentId == null) {
			return;
		}
		String name = inputView.readLine("이름: ");
		if (name == null) {
			return;
		}
		String phone = inputView.readLine("연락처 (예: 010-1234-5678): ");
		if (phone == null) {
			return;
		}
		String email = inputView.readLine("이메일 (선택, Enter: 생략): ");
		if (email == null) {
			return;
		}
		User user = userService.registerUser(studentId, name, phone, email);
		outputView.printSuccess("이용자가 등록되었습니다: " + user);
	}

	private void listAllUsers() {
		outputView.printSectionTitle("전체 이용자 목록");
		List<User> users = userService.getAllUsers();
		outputView.printUserList(users, countActiveLoans(users));
	}

	private void showUserDetail() {
		outputView.printSectionTitle("이용자 상세 조회");
		String studentId = readStudentId("학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);
		List<Loan> activeLoans = loanService.getActiveLoansByUser(user);
		int totalLoans = loanService.getLoansByUser(user).size();
		outputView.printUserDetail(user, activeLoans, totalLoans,
			toUserMap(userService.getAllUsers()), toBookMap(bookService.getAllBooks()), loanService.today());
	}

	private void searchUsers() {
		outputView.printSectionTitle("이용자 검색");
		String keyword = inputView.readLine("검색어 (학번 / 이름 / 연락처 / 이메일): ");
		if (keyword == null) {
			return;
		}
		List<User> results = userService.searchUsers(keyword);
		outputView.printSearchResultHeader(results.size());
		outputView.printUserList(results, countActiveLoans(results));
	}

	private void updateUser() {
		outputView.printSectionTitle("이용자 정보 수정");
		String studentId = readStudentId("수정할 이용자의 학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);
		outputView.printCurrentInfoForUpdate(user, "이메일을 지우려면 '-'를 입력해 주세요.");

		String name = inputView.readLine("새 이름 [" + user.getName() + "]: ");
		if (name == null) {
			return;
		}
		String phone = inputView.readLine("새 연락처 [" + user.getPhone() + "]: ");
		if (phone == null) {
			return;
		}
		String currentEmail = user.getEmail().isEmpty() ? "-" : user.getEmail();
		String email = inputView.readLine("새 이메일 [" + currentEmail + "]: ");
		if (email == null) {
			return;
		}

		// Enter만 누른 항목은 기존 값을 그대로 쓰고, 이메일에 '-'를 입력하면 지운다.
		if (name.isBlank()) {
			name = user.getName();
		}
		if (phone.isBlank()) {
			phone = user.getPhone();
		}
		if (email.isBlank()) {
			email = user.getEmail();
		} else if (email.trim().equals("-")) {
			email = "";
		}

		userService.updateUser(user, name, phone, email);
		outputView.printSuccess("이용자 정보가 수정되었습니다: " + user);
	}

	private void deleteUser() {
		outputView.printSectionTitle("이용자 삭제");
		String studentId = readStudentId("삭제할 이용자의 학번: ");
		if (studentId == null) {
			return;
		}
		User user = userService.getUserByStudentId(studentId);
		outputView.printDeleteTarget(user);
		if (!inputView.readConfirmation("정말 삭제하시겠습니까? (y/N): ")) {
			outputView.printCancel("이용자 삭제를 취소했습니다.");
			return;
		}
		userService.deleteUser(user);
		outputView.printSuccess("이용자가 삭제되었습니다: " + user);
	}

	/** 이용자 id -> 현재 대여 중인 권수 */
	private Map<Integer, Integer> countActiveLoans(List<User> users) {
		Map<Integer, Integer> counts = new HashMap<>();
		for (User user : users) {
			counts.put(user.getId(), loanService.getActiveLoansByUser(user).size());
		}
		return counts;
	}
}
