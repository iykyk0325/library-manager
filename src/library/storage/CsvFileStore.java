package library.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import library.exception.StorageException;
import library.storage.mapper.CsvMapper;

/**
 * CSV 파일 하나를 읽고 쓰는 클래스.
 * 어떤 객체를 저장할지는 CsvMapper가 정하므로 Book, User, Loan 모두 이 클래스 하나로 저장한다.
 *
 * @param <T> 저장할 객체의 타입
 */
public class CsvFileStore<T> {

	private final Path path;
	private final CsvMapper<T> mapper;

	public CsvFileStore(Path path, CsvMapper<T> mapper) {
		this.path = path;
		this.mapper = mapper;
	}

	public List<T> load() {
		List<T> items = new ArrayList<>();
		if (!Files.exists(path)) {
			return items;
		}

		try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			reader.readLine(); // 첫 줄은 헤더이므로 건너뛴다.
			String line;
			int lineNumber = 1;
			while ((line = reader.readLine()) != null) {
				lineNumber++;
				if (line.isBlank()) {
					continue;
				}
				String[] fields = line.split(",", -1); // -1: 마지막 빈 칸(반납일 없음)도 유지
				try {
					items.add(mapper.fromCsv(fields));
				} catch (RuntimeException e) {
					throw new StorageException(
						path.getFileName() + " " + lineNumber + "번째 줄을 읽을 수 없습니다: " + e.getMessage());
				}
			}
		} catch (IOException e) {
			throw new StorageException(path.getFileName() + " 파일을 읽을 수 없습니다: " + e.getMessage());
		}
		return items;
	}

	public void save(List<T> items) {
		try {
			Path parent = path.toAbsolutePath().getParent();
			Files.createDirectories(parent);
			try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				writer.write(mapper.getHeader());
				writer.newLine();
				for (T item : items) {
					writer.write(mapper.toCsv(item));
					writer.newLine();
				}
			}
		} catch (IOException e) {
			throw new StorageException(path.getFileName() + " 파일에 저장할 수 없습니다: " + e.getMessage());
		}
	}
}
