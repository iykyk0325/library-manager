package library.repository;

import java.util.ArrayList;
import java.util.List;

import library.model.Book;
import library.model.BookCategory;
import library.storage.CsvFileStore;

/**
 * 도서 목록을 ArrayList로 관리하고, 변경될 때마다 books.csv에 저장한다.
 */
public class BookRepository {

	private final CsvFileStore<Book> fileStore;
	private final List<Book> books;

	public BookRepository(CsvFileStore<Book> fileStore) {
		this.fileStore = fileStore;
		this.books = fileStore.load();
	}

	public List<Book> findAll() {
		return new ArrayList<>(books);
	}

	public Book findById(int id) {
		for (Book book : books) {
			if (book.getId() == id) {
				return book;
			}
		}
		return null;
	}

	public Book findBySerialNumber(String serialNumber) {
		for (Book book : books) {
			if (book.getSerialNumber().equals(serialNumber)) {
				return book;
			}
		}
		return null;
	}

	public List<Book> findByKeyword(String keyword) {
		String lowerKeyword = keyword.toLowerCase();
		List<Book> result = new ArrayList<>();
		for (Book book : books) {
			if (book.getSerialNumber().contains(lowerKeyword)
				|| book.getTitle().toLowerCase().contains(lowerKeyword)
				|| book.getAuthor().toLowerCase().contains(lowerKeyword)) {
				result.add(book);
			}
		}
		return result;
	}

	public List<Book> findByCategory(BookCategory category) {
		List<Book> result = new ArrayList<>();
		for (Book book : books) {
			if (book.getCategory() == category) {
				result.add(book);
			}
		}
		return result;
	}

	public int nextId() {
		int maxId = 0;
		for (Book book : books) {
			if (book.getId() > maxId) {
				maxId = book.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Book book) {
		books.add(book);
		fileStore.save(books);
	}

	public void update(Book book) {
		for (int i = 0; i < books.size(); i++) {
			if (books.get(i).getId() == book.getId()) {
				books.set(i, book);
				break;
			}
		}
		fileStore.save(books);
	}

	public void delete(Book book) {
		books.remove(book);
		fileStore.save(books);
	}
}
