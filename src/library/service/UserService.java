package library.service;

import java.util.List;

import library.exception.LibraryException;
import library.model.User;
import library.repository.LoanRepository;
import library.repository.UserRepository;
import library.util.Validator;

/**
 * 이용자 등록, 조회, 검색, 수정, 삭제 기능을 담당한다.
 */
public class UserService {

	private final UserRepository userRepository;
	private final LoanRepository loanRepository;

	public UserService(UserRepository userRepository, LoanRepository loanRepository) {
		this.userRepository = userRepository;
		this.loanRepository = loanRepository;
	}

	public User registerUser(String studentId, String name, String phone, String email) {
		User user = new User(userRepository.nextId(), studentId, name, phone, email);
		if (userRepository.findByStudentId(user.getStudentId()) != null) {
			throw new LibraryException("이미 등록된 학번입니다: " + user.getStudentId());
		}
		if (userRepository.findByPhone(user.getPhone()) != null) {
			throw new LibraryException("이미 등록된 연락처입니다: " + user.getPhone());
		}
		userRepository.add(user);
		return user;
	}

	public User getUserByStudentId(String studentId) {
		String validStudentId = Validator.requireStudentId(studentId);
		User user = userRepository.findByStudentId(validStudentId);
		if (user == null) {
			throw new LibraryException("존재하지 않는 학번입니다: " + validStudentId);
		}
		return user;
	}

	public User findUserById(int id) {
		return userRepository.findById(id);
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public List<User> searchUsers(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			throw new LibraryException("검색어를 입력해 주세요.");
		}
		return userRepository.findByKeyword(keyword.trim());
	}

	public void updateUser(User user, String name, String phone, String email) {
		// 다른 이용자가 이미 쓰고 있는 연락처로는 바꿀 수 없다.
		User samePhoneUser = userRepository.findByPhone(Validator.requirePhone(phone));
		if (samePhoneUser != null && samePhoneUser.getId() != user.getId()) {
			throw new LibraryException("이미 등록된 연락처입니다: " + samePhoneUser.getPhone());
		}
		user.updateInfo(name, phone, email);
		userRepository.update(user);
	}

	public void deleteUser(User user) {
		int activeCount = loanRepository.findActiveByUserId(user.getId()).size();
		if (activeCount > 0) {
			throw new LibraryException(
				"대여 중인 도서가 " + activeCount + "권 있는 이용자는 삭제할 수 없습니다: " + user.getLabel());
		}
		userRepository.delete(user);
	}
}
