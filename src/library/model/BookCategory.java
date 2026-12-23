package library.model;

import library.exception.LibraryException;

public enum BookCategory {

	NOVEL_POETRY("소설/시"),
	ESSAY("에세이"),
	HUMANITIES("인문"),
	HISTORY("역사"),
	ART("예술"),
	RELIGION("종교"),
	SOCIETY("사회"),
	SCIENCE("과학"),
	ECONOMY_MANAGEMENT("경제/경영");

	private final String displayName;

	BookCategory(String displayName) {
		this.displayName = displayName;
	}

	/**
	 * 사용자가 입력한 번호(1~9) 또는 이름(예: 인문)으로 카테고리를 찾는다.
	 */
	public static BookCategory fromInput(String input) {
		if (input == null || input.isBlank()) {
			throw new LibraryException("카테고리를 입력해 주세요.");
		}
		String trimmed = input.trim();
		BookCategory[] categories = values();

		if (trimmed.matches("\\d{1,2}")) {
			int number = Integer.parseInt(trimmed);
			if (number < 1 || number > categories.length) {
				throw new LibraryException("카테고리 번호는 1~" + categories.length + " 사이로 입력해 주세요.");
			}
			return categories[number - 1];
		}

		for (BookCategory category : categories) {
			if (category.displayName.equals(trimmed)) {
				return category;
			}
		}
		throw new LibraryException("존재하지 않는 카테고리입니다: " + trimmed);
	}

	public String getDisplayName() {
		return displayName;
	}

	@Override
	public String toString() {
		return displayName;
	}
}
