package library.repository;

import java.util.ArrayList;
import java.util.List;

import library.model.Loan;
import library.storage.CsvFileStore;

/**
 * 대여 기록을 ArrayList로 관리하고, 변경될 때마다 loans.csv에 저장한다.
 * 대여 기록은 이력으로 남겨야 하므로 삭제 메소드는 만들지 않았다.
 */
public class LoanRepository {

	private final CsvFileStore<Loan> fileStore;
	private final List<Loan> loans;

	public LoanRepository(CsvFileStore<Loan> fileStore) {
		this.fileStore = fileStore;
		this.loans = fileStore.load();
	}

	public List<Loan> findAll() {
		return new ArrayList<>(loans);
	}

	public List<Loan> findActive() {
		List<Loan> result = new ArrayList<>();
		for (Loan loan : loans) {
			if (!loan.isReturned()) {
				result.add(loan);
			}
		}
		return result;
	}

	public List<Loan> findByUserId(int userId) {
		List<Loan> result = new ArrayList<>();
		for (Loan loan : loans) {
			if (loan.getUserId() == userId) {
				result.add(loan);
			}
		}
		return result;
	}

	public List<Loan> findActiveByUserId(int userId) {
		List<Loan> result = new ArrayList<>();
		for (Loan loan : loans) {
			if (loan.getUserId() == userId && !loan.isReturned()) {
				result.add(loan);
			}
		}
		return result;
	}

	public List<Loan> findByBookId(int bookId) {
		List<Loan> result = new ArrayList<>();
		for (Loan loan : loans) {
			if (loan.getBookId() == bookId) {
				result.add(loan);
			}
		}
		return result;
	}

	public Loan findActiveByBookId(int bookId) {
		for (Loan loan : loans) {
			if (loan.getBookId() == bookId && !loan.isReturned()) {
				return loan;
			}
		}
		return null;
	}

	public int nextId() {
		int maxId = 0;
		for (Loan loan : loans) {
			if (loan.getId() > maxId) {
				maxId = loan.getId();
			}
		}
		return maxId + 1;
	}

	public void add(Loan loan) {
		loans.add(loan);
		fileStore.save(loans);
	}

	public void update(Loan loan) {
		for (int i = 0; i < loans.size(); i++) {
			if (loans.get(i).getId() == loan.getId()) {
				loans.set(i, loan);
				break;
			}
		}
		fileStore.save(loans);
	}
}
