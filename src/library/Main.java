package library;

import java.nio.file.Path;

import library.controller.MainController;
import library.exception.StorageException;
import library.model.Book;
import library.model.Loan;
import library.model.User;
import library.repository.BookRepository;
import library.repository.LoanRepository;
import library.repository.UserRepository;
import library.service.BookService;
import library.service.LoanService;
import library.service.UserService;
import library.storage.CsvFileStore;
import library.storage.mapper.BookCsvMapper;
import library.storage.mapper.LoanCsvMapper;
import library.storage.mapper.UserCsvMapper;
import library.view.InputView;
import library.view.OutputView;

/**
 * 프로그램 시작 지점.
 * data 폴더의 CSV 파일을 불러와 저장소(Repository) -> 서비스(Service) -> 컨트롤러(Controller) 순서로 객체를 만든다.
 */
public class Main {

	public static void main(String[] args) {
		Path dataDir = Path.of("data");

		try {
			BookRepository bookRepository = new BookRepository(
				new CsvFileStore<Book>(dataDir.resolve("books.csv"), new BookCsvMapper()));
			UserRepository userRepository = new UserRepository(
				new CsvFileStore<User>(dataDir.resolve("users.csv"), new UserCsvMapper()));
			LoanRepository loanRepository = new LoanRepository(
				new CsvFileStore<Loan>(dataDir.resolve("loans.csv"), new LoanCsvMapper()));

			BookService bookService = new BookService(bookRepository);
			UserService userService = new UserService(userRepository, loanRepository);
			LoanService loanService = new LoanService(bookRepository, loanRepository);

			System.out.println("[완료] 데이터를 불러왔습니다: " + dataDir.toAbsolutePath().normalize());

			MainController mainController = new MainController(bookService, userService, loanService,
				new InputView(), new OutputView());
			mainController.run();
		} catch (StorageException e) {
			System.out.println("[저장소 오류] 프로그램을 시작할 수 없습니다: " + e.getMessage());
			System.out.println("data 폴더의 CSV 파일 형식을 확인해 주세요.");
		}
	}
}
