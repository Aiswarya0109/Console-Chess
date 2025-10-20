package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RookTest {

    private Board board;
    private Rook rook;

    @BeforeEach
    void setup() {
        board = new Board();
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
        rook = new Rook(Color.WHITE, new Position(3,3));
        board.setPiece(new Position(3,3), rook);
    }

    @Test
    void testRookMovesStraightLines() {
        List<Position> moves = rook.allowedMoves(board);
        assertTrue(moves.contains(new Position(3,0)));
        assertTrue(moves.contains(new Position(0,3)));
        assertTrue(moves.contains(new Position(7,3)));
        assertTrue(moves.contains(new Position(3,7)));
    }

    @Test
    void testRookBlockedByPieces() {
        board.setPiece(new Position(3,5), new Pawn(Color.WHITE, new Position(3,5)));
        board.setPiece(new Position(5,3), new Pawn(Color.BLACK, new Position(5,3)));

        List<Position> moves = rook.allowedMoves(board);
        assertFalse(moves.contains(new Position(3,6)));
        assertFalse(moves.contains(new Position(3,5)));
        assertTrue(moves.contains(new Position(5,3))); // capture enemy allowed
    }
}
