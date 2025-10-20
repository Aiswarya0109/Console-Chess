package input;

public class Position {
    private final int row;
    private final int col;

    public Position(int row, int col) {
        if (row < 0 || row > 7 || col < 0 || col > 7) {
            throw new IllegalArgumentException("Row and column must be between 0 and 7");
        }
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return p.row == row && p.col == col;
    }

    @Override
    public int hashCode() {
        return row * 31 + col;
    }

    @Override
    public String toString() {
        return "" + (char)('a' + col) + (8 - row);
    }

    public static Position fromAlgebraic(String s) {
        s = s.trim().toLowerCase();
        if (s.length() != 2) throw new IllegalArgumentException("Invalid square: " + s);
        int col = s.charAt(0) - 'a';
        int row = 8 - Character.getNumericValue(s.charAt(1));
        return new Position(row, col);
    }
}
