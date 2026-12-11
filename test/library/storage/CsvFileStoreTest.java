package library.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import library.exception.StorageException;
import library.model.Book;
import library.model.BookCategory;
import library.model.Loan;
import library.storage.mapper.BookCsvMapper;
import library.storage.mapper.LoanCsvMapper;

class CsvFileStoreTest {

	// 테스트마다 새로 만들어지는 임시 폴더 (실제 data 폴더는 건드리지 않는다)
	@TempDir
	Path tempDir;

	@Test
	@DisplayName("파일이 없으면 빈 목록을 돌려준다 (처음 실행)")
	void loadWhenFileNotExists() {
		CsvFileStore<Book> store = new CsvFileStore<>(tempDir.resolve("books.csv"), new BookCsvMapper());
		assertTrue(store.load().isEmpty());
	}

	@Test
	@DisplayName("저장한 도서를 다시 불러오면 내용이 같다")
	void saveAndLoadBooks() {
		CsvFileStore<Book> store = new CsvFileStore<>(tempDir.resolve("books.csv"), new BookCsvMapper());
		List<Book> books = new ArrayList<>();
		books.add(new Book(1, "9788994638225", "채식주의자", "한강", BookCategory.NOVEL_POETRY, true));
		books.add(new Book(2, "9788983711892", "코스모스", "칼 세이건", BookCategory.SCIENCE, false));
		store.save(books);

		List<Book> loaded = store.load();
		assertEquals(2, loaded.size());
		assertEquals("코스모스", loaded.get(1).getTitle());
		assertEquals(BookCategory.SCIENCE, loaded.get(1).getCategory());
		assertEquals(false, loaded.get(1).isAvailable());
	}

	@Test
	@DisplayName("반납일이 없는 대여 기록도 저장 후 그대로 불러온다")
	void saveAndLoadLoanWithoutReturnDate() {
		CsvFileStore<Loan> store = new CsvFileStore<>(tempDir.resolve("loans.csv"), new LoanCsvMapper());
		List<Loan> loans = new ArrayList<>();
		loans.add(new Loan(1, 3, 5, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15), null));
		store.save(loans);

		Loan loaded = store.load().get(0);
		assertEquals(5, loaded.getBookId());
		assertNull(loaded.getReturnedAt());
	}

	@Test
	@DisplayName("형식이 잘못된 줄이 있으면 몇 번째 줄인지 알려 주는 StorageException")
	void brokenFile() throws IOException {
		Path file = tempDir.resolve("books.csv");
		Files.writeString(file, "id,serialNumber,title,author,category,available\n"
			+ "1,9788994638225,채식주의자,한강,NOVEL_POETRY,true\n"
			+ "2,123,잘못된 줄,누군가,SCIENCE,true\n", StandardCharsets.UTF_8);
		CsvFileStore<Book> store = new CsvFileStore<>(file, new BookCsvMapper());

		StorageException e = assertThrows(StorageException.class, () -> store.load());
		assertTrue(e.getMessage().contains("3번째 줄"));
	}
}
