/** Links one item to one member, with the day it is due back. */
public class Loan {
    private final LibraryItem item;
    private final Member member;
    private final int dueDay;
    private final int finePerDay;

    public Loan(LibraryItem item, Member member, int dueDay) {
        if (!(item instanceof Borrowable borrowable))
            throw new IllegalArgumentException(item.getId() + " is not borrowable");
        this.item = item;
        this.member = member;
        this.dueDay = dueDay;
        this.finePerDay = borrowable.getFinePerDay();
    }

    public LibraryItem getItem() { return item; }
    public Member getMember() { return member; }
    public int getDueDay() { return dueDay; }

    /** 0 if returned on or before the due day. */
    public int daysLate(int today) {
        return Math.max(0, today - dueDay);
    }

    public int fine(int today) {
        return daysLate(today) * finePerDay;
    }
}
