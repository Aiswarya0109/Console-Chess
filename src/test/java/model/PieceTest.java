package model;

import input.Position;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import view.Board;

/**
 * Unit tests for the abstract Piece base class.
 * Since Piece is abstract, we create a simple dummy subclass for testing.
 */
class PieceTest {

    static class DummyPiece extends Piece {
        public DummyPiece(Color color, Position pos) { super(color, pos); }
        @Override public char symbol() { return 'X'; }
        @Override public java.util.List<Position> allowedMoves(Board b) { return java.util.Collections.emptyList(); }
    }

    @Test
    void testConstructorAndGetters() {
        Position pos = new Position(0, 0);
        DummyPiece piece = new DummyPiece(Color.WHITE, pos);

        assertEquals(Color.WHITE, piece.getColor());
        assertEquals(pos, piece.getPosition());
        assertFalse(piece.hasMoved());
    }

    @Test
    void testSetters() {
        Position pos1 = new Position(0, 0);
        DummyPiece piece = new DummyPiece(Color.BLACK, pos1);

        piece.setMoved(true);
        assertTrue(piece.hasMoved());

        Position pos2 = new Position(1, 1);
        piece.setPosition(pos2);
        assertEquals(pos2, piece.getPosition());
    }

    @Test
    void testInBounds() {
        DummyPiece piece = new DummyPiece(Color.WHITE, new Position(0, 0));

        // access protected method via subclass
        assertTrue(piece.inBounds(0, 0));
        assertTrue(piece.inBounds(7, 7));
        assertFalse(piece.inBounds(-1, 4));
        assertFalse(piece.inBounds(8, 8));
    }
}
