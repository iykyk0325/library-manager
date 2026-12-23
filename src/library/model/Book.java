package library.model;

import library.exception.LibraryException;
import library.util.Validator;

/**
 * 도서 한 권의 정보를 나타내는 클래스.
 * id는 프로그램 내부에서 쓰는 번호이고, 사용자는 일련번호(13자리)로 도서를 구분한다.
 */
public class Book {

	private final int id;
	private final String serialNumber;
	private String title;
	private String author;
	private BookCategory category;
	private boolean available;

	public Book(int id, String serialNumber, String title, String author, BookCategory category, boolean available) {
		if (category == null) {
			throw new LibraryException("카테고리를 선택해 주세요.");
		}
		this.id = id;
		this.serialNumber = Validator.requireSerialNumber(serialNumber);
		this.title = Validator.requireText(title, "제목");
		this.author = Validator.requireText(author, "저자");
		this.category = category;
		this.available = available;
	}

	public int getId() {
		return id;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public BookCategory getCategory() {
		return category;
	}

	public boolean isAvailable() {
		return available;
	}

	public String getStatusLabel() {
		if (available) {
			return "대여 가능";
		}
		return "대여 중";
	}

	public String getLabel() {
		return title + "(" + serialNumber + ")";
	}

	public void updateInfo(String title, String author, BookCategory category) {
		if (category == null) {
			throw new LibraryException("카테고리를 선택해 주세요.");
		}
		String newTitle = Validator.requireText(title, "제목");
		String newAuthor = Validator.requireText(author, "저자");
		this.title = newTitle;
		this.author = newAuthor;
		this.category = category;
	}

	public void markAsLoaned() {
		if (!available) {
			throw new LibraryException("이미 대여 중인 도서입니다: " + getLabel());
		}
		available = false;
	}

	public void markAsReturned() {
		if (available) {
			throw new LibraryException("대여 중이 아닌 도서입니다: " + getLabel());
		}
		available = true;
	}

	@Override
	public String toString() {
		return "[" + serialNumber + "] " + title
			+ " | 저자: " + author
			+ " | 카테고리: " + category.getDisplayName()
			+ " | 상태: " + getStatusLabel();
	}
}
