package library.service;

import java.util.List;

import library.exception.LibraryException;
import library.model.Book;
import library.model.BookCategory;
import library.repository.BookRepository;
import library.util.Validator;

/**
 * 도서 등록, 조회, 검색, 수정, 삭제 기능을 담당한다.
 */
public class BookService {

	/** 일련번호를 입력하지 않았을 때 자동으로 붙이는 번호의 앞부분 (뒤에 6자리 순번) */
	private static final String AUTO_SERIAL_PREFIX = "9788900";

	private final BookRepository bookRepository;

	public BookService(BookRepository bookRepository) {
		this.bookRepository = bookRepository;
	}

	public Book registerBook(String serialNumber, String title, String author, BookCategory category) {
		if (serialNumber == null || serialNumber.isBlank()) {
			serialNumber = createSerialNumber();
		}
		Book book = new Book(bookRepository.nextId(), serialNumber, title, author, category, true);
		if (bookRepository.findBySerialNumber(book.getSerialNumber()) != null) {
			throw new LibraryException("이미 등록된 일련번호입니다: " + book.getSerialNumber());
		}
		bookRepository.add(book);
		return book;
	}

	public Book getBookBySerialNumber(String serialNumber) {
		String validSerialNumber = Validator.requireSerialNumber(serialNumber);
		Book book = bookRepository.findBySerialNumber(validSerialNumber);
		if (book == null) {
			throw new LibraryException("존재하지 않는 일련번호입니다: " + validSerialNumber);
		}
		return book;
	}

	public List<Book> getAllBooks() {
		return bookRepository.findAll();
	}

	public List<Book> searchBooks(String keyword) {
		if (keyword == null || keyword.isBlank()) {
			throw new LibraryException("검색어를 입력해 주세요.");
		}
		return bookRepository.findByKeyword(keyword.trim());
	}

	public List<Book> searchBooksByCategory(BookCategory category) {
		return bookRepository.findByCategory(category);
	}

	public void updateBook(Book book, String title, String author, BookCategory category) {
		book.updateInfo(title, author, category);
		bookRepository.update(book);
	}

	public void deleteBook(Book book) {
		if (!book.isAvailable()) {
			throw new LibraryException("대여 중인 도서는 삭제할 수 없습니다: " + book.getLabel());
		}
		bookRepository.delete(book);
	}

	/**
	 * 자동 일련번호를 만든다. (예: 9788900000001, 9788900000002, ...)
	 * 이미 자동으로 붙인 번호 중 가장 큰 순번 + 1을 사용한다.
	 */
	private String createSerialNumber() {
		int maxNumber = 0;
		for (Book book : bookRepository.findAll()) {
			String serial = book.getSerialNumber();
			if (serial.startsWith(AUTO_SERIAL_PREFIX)) {
				int number = Integer.parseInt(serial.substring(AUTO_SERIAL_PREFIX.length()));
				if (number > maxNumber) {
					maxNumber = number;
				}
			}
		}
		if (maxNumber >= 999999) {
			throw new LibraryException("자동으로 붙일 수 있는 일련번호를 모두 사용했습니다. 일련번호를 직접 입력해 주세요.");
		}
		return AUTO_SERIAL_PREFIX + String.format("%06d", maxNumber + 1);
	}
}
