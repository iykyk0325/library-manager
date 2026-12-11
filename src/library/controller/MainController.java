package library.controller;

import library.service.BookService;
import library.service.LoanService;
import library.service.UserService;
import library.view.InputView;
import library.view.OutputView;

/**
 * [메인 메뉴]를 보여 주고, 고른 번호에 따라 도서·이용자·대여 컨트롤러를 실행한다.
 */
public class MainController extends BaseController {

	private final BookService bookService;
	private final UserService userService;
	private final LoanService loanService;
	private final BookController bookController;
	private final UserController userController;
	private final LoanController loanController;

	public MainController(BookService bookService, UserService userService, LoanService loanService,
		InputView inputView, OutputView outputView) {
		super(inputView, outputView);
		this.bookService = bookService;
		this.userService = userService;
		this.loanService = loanService;
		this.bookController = new BookController(bookService, userService, loanService, inputView, outputView);
		this.userController = new UserController(userService, bookService, loanService, inputView, outputView);
		this.loanController = new LoanController(loanService, userService, bookService, inputView, outputView);
	}

	@Override
	public void run() {
		outputView.printWelcome(loanService.today(), bookService.getAllBooks().size(),
			userService.getAllUsers().size(), loanService.getActiveLoans().size());

		while (true) {
			outputView.printMainMenu();
			String choice = inputView.readLine("메뉴 선택 > ");
			if (choice == null || choice.trim().equals("0")) {
				break;
			}
			switch (choice.trim()) {
				case "1":
					bookController.run();
					break;
				case "2":
					userController.run();
					break;
				case "3":
					loanController.run();
					break;
				default:
					outputView.printGuide("올바른 메뉴 번호(0~3)를 입력해 주세요.");
			}
		}
		outputView.printExitMessage();
	}
}
