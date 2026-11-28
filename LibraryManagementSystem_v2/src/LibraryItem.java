/** Common parent of every item in the library. */
public abstract class LibraryItem {
    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }

    /** BOOK, MAGAZINE or REFERENCE - used in reports. */
    public abstract String getType();

    /** Rule: "items decide whether they can be borrowed". */
    public boolean isBorrowable() {
        return this instanceof Borrowable;
    }

    public void checkBorrowable() throws ItemNotAvailableException {
        if (!isBorrowable())
            throw new ItemNotAvailableException(id + " cannot be borrowed");
    }
}
