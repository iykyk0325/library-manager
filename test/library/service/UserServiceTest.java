package library.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import library.exception.LibraryException;
import library.model.Loan;
import library.model.User;
import library.repository.LoanRepository;
import library.repository.UserRepository;
import library.storage.CsvFileStore;
import library.storage.mapper.LoanCsvMapper;
import library.storage.mapper.UserCsvMapper;

class UserServiceTest {

	@TempDir
	Path tempDir;

	private UserService userService;
	private LoanRepository loanRepository;
	private User minsu;

	@BeforeEach
	void setUp() {
		UserRepository userRepository = new UserRepository(
			new CsvFileStore<>(tempDir.resolve("users.csv"), new UserCsvMapper()));
		loanRepository = new LoanRepository(
			new CsvFileStore<>(tempDir.resolve("loans.csv"), new LoanCsvMapper()));
		userService = new UserService(userRepository, loanRepository);

		minsu = userService.registerUser("20240001", "김민수", "010-1234-5678", "minsu@example.com");
		userService.registerUser("20240002", "이서연", "010-2345-6789", "");
	}

	@Test
	@DisplayName("학번으로 이용자를 찾는다")
	void findByStudentId() {
		assertEquals("이서연", userService.getUserByStudentId("20240002").getName());
	}

	@Test
	@DisplayName("이미 등록된 학번이나 연락처로는 등록할 수 없다")
	void duplicate() {
		assertThrows(LibraryException.class,
			() -> userService.registerUser("20240001", "다른 사람", "010-0000-0000", ""));
		assertThrows(LibraryException.class,
			() -> userService.registerUser("20249999", "다른 사람", "010-1234-5678", ""));
		assertEquals(2, userService.getAllUsers().size());
	}

	@Test
	@DisplayName("다른 이용자의 연락처로 수정할 수 없고, 자기 연락처 그대로는 수정 가능")
	void updatePhone() {
		assertThrows(LibraryException.class,
			() -> userService.updateUser(minsu, "김민수", "010-2345-6789", ""));

		userService.updateUser(minsu, "김민수2", "010-1234-5678", "");
		assertEquals("김민수2", userService.getUserByStudentId("20240001").getName());
	}

	@Test
	@DisplayName("빌린 도서가 있는 이용자는 삭제할 수 없다")
	void deleteUserWithLoan() {
		loanRepository.add(new Loan(1, minsu.getId(), 1, LocalDate.now(), LocalDate.now().plusDays(14), null));
		assertThrows(LibraryException.class, () -> userService.deleteUser(minsu));
	}

	@Test
	@DisplayName("빌린 도서가 없는 이용자는 삭제된다")
	void deleteUser() {
		User seoyeon = userService.getUserByStudentId("20240002");
		userService.deleteUser(seoyeon);
		assertEquals(1, userService.getAllUsers().size());
		assertThrows(LibraryException.class, () -> userService.getUserByStudentId("20240002"));
	}
}
