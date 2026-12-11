package library.storage.mapper;

import java.time.LocalDate;

import library.exception.StorageException;
import library.model.Loan;

/**
 * Loan <-> CSV 한 줄 (id,userId,bookId,loanedAt,dueDate,returnedAt)
 * 반납하지 않은 기록은 returnedAt 칸을 비워 둔다.
 */
public class LoanCsvMapper implements CsvMapper<Loan> {

	@Override
	public String getHeader() {
		return "id,userId,bookId,loanedAt,dueDate,returnedAt";
	}

	@Override
	public String toCsv(Loan loan) {
		String returnedText = "";
		if (loan.getReturnedAt() != null) {
			returnedText = loan.getReturnedAt().toString();
		}
		return loan.getId() + ","
			+ loan.getUserId() + ","
			+ loan.getBookId() + ","
			+ loan.getLoanedAt() + ","
			+ loan.getDueDate() + ","
			+ returnedText;
	}

	@Override
	public Loan fromCsv(String[] fields) {
		if (fields.length != 6) {
			throw new StorageException("항목 개수가 6개가 아닙니다.");
		}
		int id = Integer.parseInt(fields[0].trim());
		int userId = Integer.parseInt(fields[1].trim());
		int bookId = Integer.parseInt(fields[2].trim());
		LocalDate loanedAt = LocalDate.parse(fields[3].trim());
		LocalDate dueDate = LocalDate.parse(fields[4].trim());
		LocalDate returnedAt = null;
		if (!fields[5].isBlank()) {
			returnedAt = LocalDate.parse(fields[5].trim());
		}
		return new Loan(id, userId, bookId, loanedAt, dueDate, returnedAt);
	}
}
