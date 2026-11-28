import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Common parent of all members. Each subclass decides its limit and loan period. */
public abstract class Member {
    private final String id;
    private final String name;
    private final List<Loan> loans = new ArrayList<>();

    protected Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    /** Read-only view, so no other class can change a member's loans directly. */
    public List<Loan> getLoans() { return Collections.unmodifiableList(loans); }

    public abstract int getMaxItems();
    public abstract int getLoanPeriod();

    public boolean hasReachedLimit() {
        return loans.size() >= getMaxItems();
    }

    /** Rule: "members decide how many items they may hold". */
    public void checkCanBorrow() throws BorrowLimitExceededException {
        if (hasReachedLimit())
            throw new BorrowLimitExceededException(id + " has reached the limit of " + getMaxItems());
    }

    public boolean holds(LibraryItem item) {
        for (Loan loan : loans)
            if (loan.getItem() == item) return true;
        return false;
    }

    void addLoan(Loan loan) { loans.add(loan); }        // package-private: only Library calls these
    void removeLoan(Loan loan) { loans.remove(loan); }
}
