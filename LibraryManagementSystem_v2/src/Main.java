import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/** Entry point: reads commands from standard input until it ends and prints each result. */
public class Main {
    public static void main(String[] args) throws IOException {
        CommandProcessor processor = new CommandProcessor(new Library());
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            processor.execute(line).forEach(System.out::println);
        }
    }
}
