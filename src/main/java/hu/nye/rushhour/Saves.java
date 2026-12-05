package hu.nye.rushhour;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

final class Saves {
    static final String DEFAULT = """
            6 12 A
            A 3 1 H 2
            B 4 11 H 2
            C 2 4 V 2
            D 3 9 V 3
            E 1 6 H 3
            F 5 3 H 2
            G 4 6 V 2
            H 6 10 H 2
            """;

    private Saves() {
    }

    static Board parse(String text) {
        List<String> lines = text.replace("\uFEFF", "").lines().filter(s -> !s.isBlank()).toList();
        if (lines.size() < 3) {
            throw new IllegalArgumentException("Hiányos pálya.");
        }
        String[] head = lines.getFirst().strip().split("\\s+");
        if (head.length != 3 || !head[2].matches("[AB]")) {
            throw new IllegalArgumentException("Hibás fejléc.");
        }
        List<Car> cars = new ArrayList<>();
        for (String line : lines.subList(1, lines.size())) {
            String[] p = line.strip().split("\\s+");
            if (p.length != 5 || !p[0].matches("[A-Z]") || !p[3].matches("[HV]")) {
                throw new IllegalArgumentException("Hibás járműsor.");
            }
            cars.add(new Car(p[0].charAt(0), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                    p[3].equals("H"), Integer.parseInt(p[4])));
        }
        return new Board(Integer.parseInt(head[0]), Integer.parseInt(head[1]), head[2].charAt(0), cars);
    }

    static String format(Board board) {
        StringBuilder text = new StringBuilder(board.rows() + " " + board.cols() + " " + board.turn() + "\n");
        for (Car car : board.cars()) {
            text.append(car.id()).append(" ").append(car.row()).append(" ").append(car.col())
                    .append(car.horizontal() ? " H " : " V ").append(car.length()).append("\n");
        }
        return text.toString();
    }

    static void save(Path file, Session session) throws IOException {
        Properties data = new Properties();
        data.setProperty("player", session.name());
        data.setProperty("board", format(session.board()));
        try (var stream = Files.newOutputStream(file)) {
            data.storeToXML(stream, "Rush Hour");
        }
    }

    static Session restore(Path file) throws IOException {
        Properties data = new Properties();
        try (var stream = Files.newInputStream(file)) {
            data.loadFromXML(stream);
        }
        return new Session(data.getProperty("player", ""), parse(data.getProperty("board", "")));
    }
}
