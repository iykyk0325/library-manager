package library.exception;

/**
 * 잘못된 입력, 존재하지 않는 데이터, 대여 규칙 위반 등
 * 사용자에게 안내 메시지를 보여 주어야 하는 상황에서 던지는 예외.
 */
public class LibraryException extends RuntimeException {

	public LibraryException(String message) {
		super(message);
	}
}
