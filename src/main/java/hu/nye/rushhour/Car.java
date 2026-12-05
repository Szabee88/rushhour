package hu.nye.rushhour;

record Car(char id, int row, int col, boolean horizontal, int length) {
    Car shift(int distance) {
        return new Car(id, horizontal ? row : row + distance,
                horizontal ? col + distance : col, horizontal, length);
    }
}
