package todo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Arrays;
import todo.cli.Cli;
import todo.service.Services;

public final class Main {
    public static void main(String[] args) throws IOException {
        Console console = System.console();
        var input = new BufferedReader(console == null
                ? new InputStreamReader(System.in, StandardCharsets.UTF_8) : console.reader());
        var output = console == null
                ? new PrintWriter(System.out, true, StandardCharsets.UTF_8) : console.writer();
        new Cli(Services.create(Clock.systemDefaultZone()), input, output, () -> {
            if (console == null) return input.readLine();
            char[] chars = console.readPassword();
            if (chars == null) return null;
            try { return new String(chars); }
            finally { Arrays.fill(chars, ' '); }
        }).run();
    }
}
