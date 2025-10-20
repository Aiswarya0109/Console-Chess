package model;

import input.Position;
import view.Board;
import java.util.List;

public abstract class Piece {
    protected Color color;
    protected Position position;
    protected boolean hasMoved = false;

    public Piece(Color color, Position position) {
        this.color = color;
        this.position = position;
    }

    public Color getColor() { return color; }
    public Position getPosition() { return position; }
    public void setPosition(Position p) { this.position = p; }
    public boolean hasMoved() { return hasMoved; }
    public void setMoved(boolean v) { hasMoved = v; }

    public abstract char symbol();
    /**
     * Return pseudo-legal moves (ignores leaving own king in check).
     * Implementations must not check king safety.
     */
    public abstract List<Position> allowedMoves(Board board);

    /** Utility: is square inside board bounds */
    protected boolean inBounds(int r, int c) { return r>=0 && r<8 && c>=0 && c<8; }
}
