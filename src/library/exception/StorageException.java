package library.exception;

/**
 * CSV 파일을 읽거나 쓰는 중에 문제가 생겼을 때 던지는 예외.
 */
public class StorageException extends RuntimeException {

	public StorageException(String message) {
		super(message);
	}
}
