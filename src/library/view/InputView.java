package library.view;

import java.util.Scanner;

/**
 * 콘솔에서 사용자 입력을 받는 클래스.
 */
public class InputView {

	private final Scanner scanner = new Scanner(System.in);

	// 더 이상 입력이 없으면(Ctrl+D 등) null을 돌려준다.
	public String readLine(String prompt) {
		System.out.print(prompt);
		if (!scanner.hasNextLine()) {
			return null;
		}
		return scanner.nextLine();
	}

	public boolean readConfirmation(String prompt) {
		String input = readLine(prompt);
		if (input == null) {
			return false;
		}
		String answer = input.trim();
		return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
	}
}
