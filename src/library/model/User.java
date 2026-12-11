package library.model;

import library.util.Validator;

/**
 * 도서관 이용자 한 명의 정보를 나타내는 클래스.
 * id는 프로그램 내부에서 쓰는 번호이고, 사용자는 학번(8자리)으로 이용자를 구분한다.
 */
public class User {

	private final int id;
	private final String studentId;
	private String name;
	private String phone;
	private String email;

	public User(int id, String studentId, String name, String phone, String email) {
		this.id = id;
		this.studentId = Validator.requireStudentId(studentId);
		this.name = Validator.requireText(name, "이름");
		this.phone = Validator.requirePhone(phone);
		this.email = Validator.optionalEmail(email);
	}

	public int getId() {
		return id;
	}

	public String getStudentId() {
		return studentId;
	}

	public String getName() {
		return name;
	}

	public String getPhone() {
		return phone;
	}

	public String getEmail() {
		return email;
	}

	public String getLabel() {
		return name + "(" + studentId + ")";
	}

	public void updateInfo(String name, String phone, String email) {
		String newName = Validator.requireText(name, "이름");
		String newPhone = Validator.requirePhone(phone);
		String newEmail = Validator.optionalEmail(email);
		this.name = newName;
		this.phone = newPhone;
		this.email = newEmail;
	}

	@Override
	public String toString() {
		String emailText = email.isEmpty() ? "-" : email;
		return "[" + studentId + "] " + name + " | 연락처: " + phone + " | 이메일: " + emailText;
	}
}
