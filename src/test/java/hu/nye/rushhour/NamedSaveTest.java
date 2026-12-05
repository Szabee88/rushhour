package hu.nye.rushhour;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class NamedSaveTest {
    @TempDir
    Path folder;

    private void run(String commands) throws Exception {
        new Game(new Scanner(commands), mock(Scores.class), new Random(3), folder).start("missing");
    }

    @Test
    void separateNamesAndResumeAfterRestart() throws Exception {
        run("Szabi\nC -1\nxml Elso\nvege");
        run("Masik\nxml masodik\nfolytat ELSO\nxml\nvege");
        Session original = Saves.restore(folder.resolve("mentes-elso.xml"));
        Session resumed = Saves.restore(folder.resolve("mentes.xml"));
        assertEquals("Szabi", resumed.name());
        assertEquals(original.board().turn(), resumed.board().turn());
        assertEquals(Saves.format(original.board()), Saves.format(resumed.board()));
        assertEquals("Masik", Saves.restore(folder.resolve("mentes-masodik.xml")).name());
    }

    @Test
    void badNameAndMissingFileLeaveSessionIntact() throws Exception {
        run("Szabi\nxml ket szo\nxml ../rossz\nfolytat nincs\nxml jo\nvege");
        try (var files = Files.list(folder)) {
            assertEquals(1L, files.count());
        }
        assertEquals(Saves.DEFAULT, Saves.format(Saves.restore(folder.resolve("mentes-jo.xml")).board()));
    }
}
