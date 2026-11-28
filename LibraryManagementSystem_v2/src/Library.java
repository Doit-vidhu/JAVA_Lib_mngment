import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Holds all items, members and loans, and enforces the rules. Knows nothing about input text. */
public class Library {
    private final Map<String, LibraryItem> items = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();
    private final Map<String, Loan> loansByItemId = new HashMap<>();          // one loan per item
    private final Map<String, Deque<Member>> reservations = new HashMap<>();  // bonus: FIFO queue per item
    private int today = 0;

    public int getToday() { return today; }

    // ---------- adding ----------

    public void addItem(LibraryItem item) { items.put(item.getId(), item); }
    public void addMember(Member member) { members.put(member.getId(), member); }

    // ---------- lookups ----------

    private LibraryItem findItem(String id) throws ItemNotFoundException {
        LibraryItem item = items.get(id);
        if (item == null) throw new ItemNotFoundException("item " + id + " not found");
        return item;
    }

    private Member findMember(String id) throws MemberNotFoundException {
        Member member = members.get(id);
        if (member == null) throw new MemberNotFoundException("member " + id + " not found");
        return member;
    }

    private boolean isOnLoan(LibraryItem item) {
        return loansByItemId.containsKey(item.getId());
    }

    // ---------- commands ----------

    /** Lends an item and returns the due day. */
    public int borrow(String memberId, String itemId) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.checkBorrowable();
        if (isOnLoan(item))
            throw new ItemNotAvailableException(itemId + " is on loan");
        member.checkCanBorrow();
        return issue(item, member).getDueDay();
    }

    /** Creates the loan. Used by borrow() and by the reservation hand-over. */
    private Loan issue(LibraryItem item, Member member) {
        Loan loan = new Loan(item, member, today + member.getLoanPeriod());
        loansByItemId.put(item.getId(), loan);
        member.addLoan(loan);
        return loan;
    }

    /** Takes an item back. Returns the text that follows "OK ". */
    public String returnItem(String itemId) throws LibraryException {
        LibraryItem item = findItem(itemId);
        Loan loan = loansByItemId.remove(itemId);
        if (loan == null) throw new ItemNotOnLoanException(itemId + " is not on loan");
        loan.getMember().removeLoan(loan);

        String result = "fine " + loan.fine(today);
        Loan next = issueToNextReserver(item);
        if (next != null)
            result += ", issued to " + next.getMember().getId() + " due on day " + next.getDueDay();
        return result;
    }

    /** Bonus: first member in the queue who is below their limit gets the item. Others stay queued. */
    private Loan issueToNextReserver(LibraryItem item) {
        Deque<Member> queue = reservations.get(item.getId());
        if (queue == null) return null;
        Iterator<Member> it = queue.iterator();
        while (it.hasNext()) {
            Member member = it.next();
            if (!member.hasReachedLimit()) {
                it.remove();
                return issue(item, member);
            }
        }
        return null;
    }

    public void reserve(String memberId, String itemId) throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.checkBorrowable();
        if (!isOnLoan(item))
            throw new ReservationNotAllowedException(itemId + " is available");
        if (member.holds(item))
            throw new ReservationNotAllowedException(memberId + " already has " + itemId);
        Deque<Member> queue = reservations.computeIfAbsent(itemId, k -> new ArrayDeque<>());
        if (queue.contains(member))
            throw new ReservationNotAllowedException(memberId + " already reserved " + itemId);
        queue.addLast(member);
    }

    public int advance(int days) {
        today += days;
        return today;
    }

    // ---------- reports: each returns the lines to print ----------

    public List<String> search(String text) {
        String needle = text.toLowerCase();
        return items.values().stream()
                .filter(item -> item.getTitle().toLowerCase().contains(needle))
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .map(item -> item.getId() + "|" + item.getType() + "|" + item.getTitle())
                .toList();
    }

    public List<String> loans(String memberId) throws LibraryException {
        return findMember(memberId).getLoans().stream()
                .sorted(Comparator.comparingInt(Loan::getDueDay)
                        .thenComparing(loan -> loan.getItem().getId()))
                .map(loan -> loan.getItem().getId() + "|" + loan.getItem().getTitle() + "|" + loan.getDueDay())
                .toList();
    }

    public List<String> overdue() {
        Comparator<Loan> mostLateFirst =
                Comparator.comparingInt((Loan loan) -> loan.daysLate(today)).reversed();
        return loansByItemId.values().stream()
                .filter(loan -> loan.daysLate(today) > 0)
                .sorted(mostLateFirst.thenComparing(loan -> loan.getItem().getId()))
                .map(loan -> loan.getItem().getId() + "|" + loan.getMember().getId() + "|"
                        + loan.daysLate(today) + "|" + loan.fine(today))
                .toList();
    }

    public List<String> inventory() {
        return items.values().stream()
                .sorted(Comparator.comparing(LibraryItem::getId))
                .map(item -> item.getId() + "|" + item.getType() + "|" + statusOf(item))
                .toList();
    }

    private String statusOf(LibraryItem item) {
        if (!item.isBorrowable()) return "NOT_BORROWABLE";
        Loan loan = loansByItemId.get(item.getId());
        return loan == null ? "AVAILABLE" : "ON_LOAN|" + loan.getMember().getId();
    }
}
