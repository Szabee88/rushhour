package hu.nye.rushhour;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class RushHourTest {
    private static final String OPEN = "2 6 A\nA 1 1 H 2\nB 2 5 H 2";
    @TempDir
    Path folder;

    @Test
    void cannotJumpOrLoseTurnOnBadMove() {
        Board board = Saves.parse(Saves.DEFAULT);
        for (Move bad : List.of(new Move('A', 5), new Move('A', 0), new Move('C', -2))) {
            assertThrows(IllegalArgumentException.class, () -> board.play(bad));
        }
        assertEquals(Saves.DEFAULT, Saves.format(board));
        board.play(new Move('C', -1));
        assertEquals('C', board.grid()[1][4]);
        assertEquals('B', board.turn());
    }

    @Test
    void opponentCanSlideButOnlyOwnerCanExit() {
        Board board = Saves.parse(OPEN);
        assertThrows(IllegalArgumentException.class, () -> board.play(new Move('B', -6)));
        board.play(new Move('B', -4));
        assertEquals(0, board.winner());
        board.play(new Move('B', -2));
        assertEquals('B', board.winner());
        assertTrue(board.options().isEmpty());
    }

    @Test
    void fullExitRequired() {
        Board board = Saves.parse(OPEN);
        assertThrows(IllegalArgumentException.class, () -> board.play(new Move('A', 5)));
        board.play(new Move('A', 6));
        assertEquals('A', board.winner());
        assertEquals(1, board.cars().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "C 1 1 H 2", "C 1 6 H 2", "A 1 4 H 2", "C 1 4 X 2", "C 1 4 H 0", "C 1 4 H 1"})
    void rejectsBrokenLayouts(String extra) {
        String input = extra.isEmpty() ? "" : OPEN + "\n" + extra;
        assertThrows(IllegalArgumentException.class, () -> Saves.parse(input));
    }

    @Test
    void validatesHeaderAndHeroes() {
        for (String invalid : List.of(OPEN.replace("6 A", "6 X"), OPEN.replace("2 6", "0 6"),
                OPEN.replace("B 2", "C 2"))) {
            assertThrows(IllegalArgumentException.class, () -> Saves.parse(invalid));
        }
    }

    @Test
    void xmlKeepsNameLayoutAndNextPlayer() throws Exception {
        Board board = Saves.parse(OPEN);
        board.play(new Move('A', 3));
        Path file = folder.resolve("test.xml");
        Saves.save(file, new Session("Győri & Társa", board));
        Session loaded = Saves.restore(file);
        assertEquals("Győri & Társa", loaded.name());
        assertEquals(Saves.format(board), Saves.format(loaded.board()));
    }

    @Test
    void rankingSurvivesReconnect() throws Exception {
        String url = "jdbc:h2:" + folder.resolve("scores");
        try (var db = DriverManager.getConnection(url)) {
            Scores scores = new Scores(db);
            scores.register("Gép");
            scores.register("O'Brien");
            scores.win("O'Brien");
            scores.register("O'Brien");
            scores.win("O'Brien");
        }
        try (var db = DriverManager.getConnection(url)) {
            assertEquals(List.of("2  O'Brien", "0  Gép"), new Scores(db).ranking());
        }
    }

    @Test
    void commandsAndVictory() throws Exception {
        Files.writeString(folder.resolve("start"), OPEN);
        Scores scores = mock(Scores.class);
        String commands = "\nSzabi\nsugo\nlista\ntop\ntolt\nment\ntolt\nxml\nfolytat\nx\na 6\n";
        new Game(new Scanner(commands), scores, new Random(1), folder).start("start");
        verify(scores).win("Szabi");
    }

    @Test
    void missingFileStartsDefaultAndComputerMoves() throws Exception {
        String commands = "Szabi\nC -1\nment\nvege\n";
        new Game(new Scanner(commands), mock(Scores.class), new Random(3), folder).start("missing");
        Board saved = Saves.parse(Files.readString(folder.resolve("allas.txt")));
        assertEquals('A', saved.turn());
        assertEquals(12, saved.cols());
    }

    @Test
    void blockedBoardHasNoMoves() {
        assertTrue(Saves.parse("1 4 A\nA 1 1 H 2\nB 1 3 H 2").options().isEmpty());
    }
}
