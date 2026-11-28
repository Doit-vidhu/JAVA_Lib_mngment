/** Only items that can be lent out implement this. Each one decides its own fine rate. */
public interface Borrowable {
    int getFinePerDay();
}
