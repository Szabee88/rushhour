package hu.nye.rushhour;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class Game {
    private static final Logger LOG = LoggerFactory.getLogger(Game.class);
    private final Scanner input;
    private final Scores scores;
    private final Random random;
    private final Path folder;
    private Session session;

    Game(Scanner input, Scores scores, Random random, Path folder) {
        this.input = input;
        this.scores = scores;
        this.random = random;
        this.folder = folder;
    }

    void start(String filename) throws SQLException {
        Board initial;
        try {
            initial = Saves.parse(Files.readString(folder.resolve(filename)));
        } catch (IOException | IllegalArgumentException ex) {
            LOG.warn("Beépített pálya indul. Ok: {}", ex.getMessage());
            initial = Saves.parse(Saves.DEFAULT);
        }
        while (session == null) {
            System.out.print("Játékos neve: ");
            if (!input.hasNextLine()) {
                return;
            }
            try {
                session = new Session(input.nextLine(), initial);
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
        scores.register(session.name());
        scores.register("Gép");
        help();
        while (true) {
            Board board = session.board();
            show(board);
            if (board.winner() != 0) {
                String winner = board.winner() == 'A' ? session.name() : "Gép";
                scores.win(winner);
                LOG.info("Győztes: {}", winner);
                ranking();
                return;
            }
            if (board.options().isEmpty()) {
                System.out.println("Nincs lépés. Döntetlen.");
                return;
            }
            if (board.turn() == 'B') {
                computer(board);
                continue;
            }
            System.out.print(session.name() + " > ");
            if (!input.hasNextLine()) {
                return;
            }
            String line = input.nextLine().strip().toUpperCase(Locale.ROOT);
            if (line.equals("VEGE")) {
                return;
            }
            try {
                command(line, board);
            } catch (IOException | IllegalArgumentException ex) {
                System.out.println("Hiba: " + ex.getMessage());
            }
        }
    }

    private void computer(Board board) {
        var groups = List.copyOf(board.options().values());
        var moves = groups.get(random.nextInt(groups.size()));
        Move move = moves.get(random.nextInt(moves.size()));
        System.out.println("Gép: " + move.id() + " " + move.distance());
        board.play(move);
    }

    private void command(String line, Board board) throws IOException, SQLException {
        Path txt = folder.resolve("allas.txt");
        Path xml = folder.resolve("mentes.xml");
        switch (line) {
            case "SUGO" -> help();
            case "TOP" -> ranking();
            case "LISTA" -> board.options().forEach((id, moves) ->
                    System.out.println(id + " " + moves.stream().map(Move::distance).toList()));
            case "MENT" -> {
                Files.writeString(txt, Saves.format(board));
                System.out.println("Pálya mentve: allas.txt");
            }
            case "TOLT" -> session = new Session(session.name(), Saves.parse(Files.readString(txt)));
            case "XML" -> {
                Saves.save(xml, session);
                System.out.println("Meccs mentve: mentes.xml");
            }
            case "FOLYTAT" -> {
                session = Saves.restore(xml);
                scores.register(session.name());
            }
            default -> {
                if (!line.matches("[A-Z]\\s+[+-]?[0-9]+")) {
                    throw new IllegalArgumentException("Példa: C -1. Súgó: sugo");
                }
                board.play(new Move(line.charAt(0), Integer.parseInt(line.substring(1).strip())));
            }
        }
    }

    private void ranking() throws SQLException {
        System.out.println("Győzelmek  Játékos");
        scores.ranking().forEach(System.out::println);
    }

    private void help() {
        System.out.println("""
                Rush Hour | A jobbra, B balra távozik. A teljes autónak ki kell érnie.
                Bármelyik autót mozgathatod. Pozitív: jobbra/le. Negatív: balra/fel.
                Példa: C -1 | lista: szabályos távok | top: ranglista | vege: kilépés
                ment / tolt: TXT | xml / folytat: teljes meccs | sugo
                A mentés felülírja az előző azonos típusú mentést.
                """);
    }

    private void show(Board board) {
        char[][] grid = board.grid();
        System.out.print("       ");
        for (int c = 1; c <= board.cols(); c++) {
            System.out.printf("%3d", c);
        }
        System.out.println();
        for (int r = 1; r <= board.rows(); r++) {
            String row = new String(grid[r]);
            System.out.printf("%3d %s", r, row.contains("B") ? "<B " : "   ");
            for (int c = 1; c <= board.cols(); c++) {
                System.out.printf("%3c", grid[r][c] == 0 ? '.' : grid[r][c]);
            }
            System.out.println(row.contains("A") ? " A>" : "");
        }
    }
}
