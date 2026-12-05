package hu.nye.rushhour;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        try (var db = DriverManager.getConnection("jdbc:h2:./ranglista");
             var input = new Scanner(System.in, System.console() == null
                     ? java.nio.charset.StandardCharsets.UTF_8 : System.console().charset())) {
            new Game(input, new Scores(db), new Random(), Path.of("."))
                    .start(args.length == 0 ? "palya.txt" : args[0]);
        } catch (SQLException ex) {
            org.slf4j.LoggerFactory.getLogger(Main.class).error("Adatbázishiba", ex);
        }
    }
}
