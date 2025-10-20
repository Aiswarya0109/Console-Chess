package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BishopTest {

    private Board board;
    private Bishop bishop;

    @BeforeEach
    void setup() {
        board = new Board();
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
        bishop = new Bishop(Color.WHITE, new Position(3,3));
        board.setPiece(new Position(3,3), bishop);
    }

    @Test
    void testBishopMovesDiagonals() {
        List<Position> moves = bishop.allowedMoves(board);
        assertTrue(moves.contains(new Position(0,0)));
        assertTrue(moves.contains(new Position(6,6)));
        assertTrue(moves.contains(new Position(0,6)));
        assertTrue(moves.contains(new Position(6,0)));
    }

    @Test
    void testBishopBlockedAndCapture() {
        board.setPiece(new Position(5,5), new Pawn(Color.WHITE, new Position(5,5)));
        board.setPiece(new Position(1,1), new Rook(Color.BLACK, new Position(1,1)));

        List<Position> moves = bishop.allowedMoves(board);
        assertFalse(moves.contains(new Position(6,6)));
        assertFalse(moves.contains(new Position(5,5)));
        assertTrue(moves.contains(new Position(1,1))); // can capture black rook
    }
}
