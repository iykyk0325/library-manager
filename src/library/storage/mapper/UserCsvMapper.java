package library.storage.mapper;

import library.exception.StorageException;
import library.model.User;

/**
 * User <-> CSV 한 줄 (id,studentId,name,phone,email)
 */
public class UserCsvMapper implements CsvMapper<User> {

	@Override
	public String getHeader() {
		return "id,studentId,name,phone,email";
	}

	@Override
	public String toCsv(User user) {
		return user.getId() + ","
			+ user.getStudentId() + ","
			+ user.getName() + ","
			+ user.getPhone() + ","
			+ user.getEmail();
	}

	@Override
	public User fromCsv(String[] fields) {
		if (fields.length != 5) {
			throw new StorageException("항목 개수가 5개가 아닙니다.");
		}
		int id = Integer.parseInt(fields[0].trim());
		return new User(id, fields[1], fields[2], fields[3], fields[4]);
	}
}
