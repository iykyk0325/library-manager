package library.storage.mapper;

/**
 * 객체 하나와 CSV 한 줄을 서로 변환하는 방법을 정한 인터페이스.
 * Book, User, Loan마다 이 인터페이스를 구현한 클래스를 하나씩 만든다.
 *
 * @param <T> 변환할 객체의 타입
 */
public interface CsvMapper<T> {

	String getHeader();

	String toCsv(T item);

	T fromCsv(String[] fields);
}
