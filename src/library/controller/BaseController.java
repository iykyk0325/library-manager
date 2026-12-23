package library.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import library.exception.LibraryException;
import library.exception.StorageException;
import library.model.Book;
import library.model.User;
import library.view.InputView;
import library.view.OutputView;

/**
 * 도서·이용자·대여 컨트롤러가 함께 쓰는 기능을 모아 둔 부모 클래스.
 */
public abstract class BaseController {

	protected final InputView inputView;
	protected final OutputView outputView;

	protected BaseController(InputView inputView, OutputView outputView) {
		this.inputView = inputView;
		this.outputView = outputView;
	}

	/** 각 메뉴 화면을 실행한다. (0번을 고르면 돌아감) */
	public abstract void run();

	protected void handleException(RuntimeException e) {
		if (e instanceof LibraryException) {
			outputView.printGuide(e.getMessage());
		} else if (e instanceof StorageException) {
			outputView.printStorageError(e.getMessage());
		} else {
			outputView.printUnexpectedError(e.getMessage());
		}
	}

	protected String readSerialNumber(String prompt) {
		outputView.printSerialNumberGuide();
		return inputView.readLine(prompt);
	}

	protected String readStudentId(String prompt) {
		outputView.printStudentIdGuide();
		return inputView.readLine(prompt);
	}

	/** 대여 목록을 출력할 때 id로 이용자를 빨리 찾기 위해 HashMap으로 바꾼다. */
	protected Map<Integer, User> toUserMap(List<User> users) {
		Map<Integer, User> map = new HashMap<>();
		for (User user : users) {
			map.put(user.getId(), user);
		}
		return map;
	}

	/** 대여 목록을 출력할 때 id로 도서를 빨리 찾기 위해 HashMap으로 바꾼다. */
	protected Map<Integer, Book> toBookMap(List<Book> books) {
		Map<Integer, Book> map = new HashMap<>();
		for (Book book : books) {
			map.put(book.getId(), book);
		}
		return map;
	}
}
