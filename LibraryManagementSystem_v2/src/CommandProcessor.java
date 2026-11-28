import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns one input line into the lines to print.
 * Each command is registered once in the table below, with the number of fields it needs,
 * so adding a new command is a single register(...) line.
 */
public class CommandProcessor {

    @FunctionalInterface
    private interface Handler {
        List<String> handle(String[] f) throws LibraryException;
    }

    private record Command(int fields, Handler handler) { }

    private final Library library;
    private final Map<String, Command> commands = new HashMap<>();

    public CommandProcessor(Library library) {
        this.library = library;

        register("ADD_BOOK", 4, f -> { library.addItem(new Book(f[1], f[2], f[3])); return ok(""); });
        register("ADD_MAGAZINE", 4, f -> { library.addItem(new Magazine(f[1], f[2], f[3])); return ok(""); });
        register("ADD_REFERENCE", 4, f -> { library.addItem(new ReferenceBook(f[1], f[2], f[3])); return ok(""); });
        register("ADD_MEMBER", 4, f -> { library.addMember(memberType(f[3]).create(f[1], f[2])); return ok(""); });
        register("BORROW", 3, f -> ok("due on day " + library.borrow(f[1], f[2])));
        register("RETURN", 2, f -> ok(library.returnItem(f[1])));
        register("RESERVE", 3, f -> { library.reserve(f[1], f[2]); return ok("reserved"); });
        register("ADVANCE", 2, f -> ok("today is day " + library.advance(number(f[1]))));
        register("SEARCH", 2, f -> report(library.search(f[1])));
        register("LOANS", 2, f -> report(library.loans(f[1])));
        register("OVERDUE", 1, f -> report(library.overdue()));
        register("INVENTORY", 1, f -> report(library.inventory()));
    }

    private void register(String name, int fields, Handler handler) {
        commands.put(name, new Command(fields, handler));
    }

    /** Runs one line. Every error becomes a single "ERROR ..." line - this is the one catch. */
    public List<String> execute(String line) {
        try {
            String[] f = line.split("\\|", -1);
            Command command = commands.get(f[0]);
            if (command == null)
                throw new InvalidCommandException("unknown command " + f[0]);
            if (f.length != command.fields())
                throw new InvalidCommandException(f[0] + " needs " + (command.fields() - 1) + " field(s)");
            return command.handler().handle(f);
        } catch (LibraryException e) {
            return List.of("ERROR " + e.getMessage());
        }
    }

    // ---------- helpers ----------

    private static List<String> ok(String detail) {
        return List.of(detail.isEmpty() ? "OK" : "OK " + detail);
    }

    private static List<String> report(List<String> rows) {
        return rows.isEmpty() ? List.of("NONE") : rows;
    }

    private static int number(String text) throws InvalidCommandException {
        try {
            int n = Integer.parseInt(text.trim());
            if (n < 0) throw new InvalidCommandException("days cannot be negative");
            return n;
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("not a number: " + text);
        }
    }

    private static MemberType memberType(String text) throws InvalidCommandException {
        try {
            return MemberType.valueOf(text.trim());
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("unknown member type " + text);
        }
    }
}
