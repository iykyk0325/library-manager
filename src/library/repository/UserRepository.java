package library.repository;

import java.util.ArrayList;
import java.util.List;

import library.model.User;
import library.storage.CsvFileStore;

/**
 * 이용자 목록을 ArrayList로 관리하고, 변경될 때마다 users.csv에 저장한다.
 */
public class UserRepository {

	private final CsvFileStore<User> fileStore;
	private final List<User> users;

	public UserRepository(CsvFileStore<User> fileStore) {
		this.fileStore = fileStore;
		this.users = fileStore.load();
	}

	public List<User> findAll() {
		return new ArrayList<>(users);
	}

	public User findById(int id) {
		for (User user : users) {
			if (user.getId() == id) {
				return user;
			}
		}
		return null;
	}

	public User findByStudentId(String studentId) {
		for (User user : users) {
			if (user.getStudentId().equals(studentId)) {
				return user;
			}
		}
		return null;
	}

	public User findByPhone(String phone) {
		for (User user : users) {
			if (user.getPhone().equals(phone)) {
				return user;
			}
		}
		return null;
	}

	public List<User> findByKeyword(String keyword) {
		String lowerKeyword = keyword.toLowerCase();
		List<User> result = new ArrayList<>();
		for (User user : users) {
			if (user.getStudentId().contains(lowerKeyword)
				|| user.getName().toLowerCase().contains(lowerKeyword)
				|| user.getPhone().contains(lowerKeyword)
				|| user.getEmail().toLowerCase().contains(lowerKeyword)) {
				result.add(user);
			}
		}
		return result;
	}

	public int nextId() {
		int maxId = 0;
		for (User user : users) {
			if (user.getId() > maxId) {
				maxId = user.getId();
			}
		}
		return maxId + 1;
	}

	public void add(User user) {
		users.add(user);
		fileStore.save(users);
	}

	public void update(User user) {
		for (int i = 0; i < users.size(); i++) {
			if (users.get(i).getId() == user.getId()) {
				users.set(i, user);
				break;
			}
		}
		fileStore.save(users);
	}

	public void delete(User user) {
		users.remove(user);
		fileStore.save(users);
	}
}
