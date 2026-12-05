package hu.nye.rushhour;

record Session(String name, Board board) {
    Session {
        name = name.strip();
        if (name.isEmpty() || name.length() > 50 || name.equalsIgnoreCase("Gép")
                || name.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("1–50 karakteres név kell. A Gép név foglalt.");
        }
    }
}
