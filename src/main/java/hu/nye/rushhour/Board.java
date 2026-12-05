package hu.nye.rushhour;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Board {
    private final int rows;
    private final int cols;
    private final Map<Character, Car> cars = new LinkedHashMap<>();
    private char turn;
    private char winner;

    Board(int rows, int cols, char turn, List<Car> layout) {
        if (rows < 1 || cols < 1 || rows > 100 || cols > 100 || (turn != 'A' && turn != 'B')) {
            throw new IllegalArgumentException("Hibás méret vagy játékos.");
        }
        this.rows = rows;
        this.cols = cols;
        this.turn = turn;
        for (Car car : layout) {
            if (car.id() < 'A' || car.id() > 'Z' || cars.containsKey(car.id())
                    || car.length() < 2 || car.length() > 100) {
                throw new IllegalArgumentException("Hibás jármű.");
            }
            cars.put(car.id(), car);
        }
        for (char id : new char[]{'A', 'B'}) {
            if (!cars.containsKey(id) || !cars.get(id).horizontal()) {
                throw new IllegalArgumentException("Két vízszintes célautó szükséges.");
            }
        }
        grid();
    }

    int rows() {
        return rows;
    }

    int cols() {
        return cols;
    }

    char turn() {
        return turn;
    }

    char winner() {
        return winner;
    }

    List<Car> cars() {
        return List.copyOf(cars.values());
    }

    private boolean inside(Car cell) {
        return cell.row() >= 1 && cell.row() <= rows && cell.col() >= 1 && cell.col() <= cols;
    }

    char[][] grid() {
        char[][] cells = new char[rows + 1][cols + 1];
        for (Car car : cars.values()) {
            for (int i = 0; i < car.length(); i++) {
                Car cell = car.shift(i);
                if (!inside(cell) || cells[cell.row()][cell.col()] != 0) {
                    throw new IllegalArgumentException("Kilógó vagy átfedő jármű.");
                }
                cells[cell.row()][cell.col()] = car.id();
            }
        }
        return cells;
    }

    Map<Character, List<Move>> options() {
        Map<Character, List<Move>> result = new LinkedHashMap<>();
        if (winner != 0) {
            return result;
        }
        char[][] cells = grid();
        for (Car car : cars.values()) {
            List<Move> moves = new ArrayList<>();
            scan(car, -1, cells, moves);
            scan(car, 1, cells, moves);
            if (!moves.isEmpty()) {
                result.put(car.id(), moves);
            }
        }
        return result;
    }

    private void scan(Car car, int direction, char[][] cells, List<Move> moves) {
        // A mozgás irányába eső végtől indulunk.
        Car edge = direction < 0 ? car : car.shift(car.length() - 1);
        int distance = direction;
        while (inside(edge.shift(distance))) {
            Car next = edge.shift(distance);
            if (cells[next.row()][next.col()] != 0) {
                return;
            }
            moves.add(new Move(car.id(), distance));
            distance += direction;
        }
        // Az első külső mező után a jármű maradék részének is ki kell érnie.
        int exitDirection = turn == 'A' ? 1 : -1;
        if (car.id() == turn && direction == exitDirection) {
            moves.add(new Move(car.id(), distance + direction * (car.length() - 1)));
        }
    }

    void play(Move move) {
        if (!options().getOrDefault(move.id(), List.of()).contains(move)) {
            throw new IllegalArgumentException("Szabálytalan lépés. Lehetőségek: lista");
        }
        Car moved = cars.get(move.id()).shift(move.distance());
        if (!inside(moved)) {
            winner = turn;
            cars.remove(move.id());
        } else {
            cars.put(move.id(), moved);
            turn = turn == 'A' ? 'B' : 'A';
        }
    }
}
