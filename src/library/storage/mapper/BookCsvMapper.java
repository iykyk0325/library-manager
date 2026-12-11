package library.storage.mapper;

import library.exception.StorageException;
import library.model.Book;
import library.model.BookCategory;

/**
 * Book <-> CSV 한 줄 (id,serialNumber,title,author,category,available)
 */
public class BookCsvMapper implements CsvMapper<Book> {

	@Override
	public String getHeader() {
		return "id,serialNumber,title,author,category,available";
	}

	@Override
	public String toCsv(Book book) {
		return book.getId() + ","
			+ book.getSerialNumber() + ","
			+ book.getTitle() + ","
			+ book.getAuthor() + ","
			+ book.getCategory().name() + ","
			+ book.isAvailable();
	}

	@Override
	public Book fromCsv(String[] fields) {
		if (fields.length != 6) {
			throw new StorageException("항목 개수가 6개가 아닙니다.");
		}
		int id = Integer.parseInt(fields[0].trim());
		BookCategory category = BookCategory.valueOf(fields[4].trim());
		boolean available = Boolean.parseBoolean(fields[5].trim());
		return new Book(id, fields[1], fields[2], fields[3], category, available);
	}
}
