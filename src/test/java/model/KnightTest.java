package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KnightTest {

    private Board board;
    private Knight knight;

    @BeforeEach
    void setup() {
        board = new Board();
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
        knight = new Knight(Color.WHITE, new Position(4,4));
        board.setPiece(new Position(4,4), knight);
    }

    @Test
    void testKnightJumps() {
        List<Position> moves = knight.allowedMoves(board);
        assertEquals(8, moves.size());
        assertTrue(moves.contains(new Position(2,3)));
        assertTrue(moves.contains(new Position(5,6)));
    }

    @Test
    void testKnightCannotCaptureOwnPieceButCanEnemy() {
        board.setPiece(new Position(2,3), new Pawn(Color.WHITE, new Position(2,3)));
        board.setPiece(new Position(6,5), new Pawn(Color.BLACK, new Position(6,5)));

        List<Position> moves = knight.allowedMoves(board);
        assertFalse(moves.contains(new Position(2,3)));
        assertTrue(moves.contains(new Position(6,5)));
    }
}
