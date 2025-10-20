package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueenTest {

    private Board board;
    private Queen queen;

    @BeforeEach
    void setup() {
        board = new Board();
        // clear board
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
        queen = new Queen(Color.WHITE, new Position(4,4));
        board.setPiece(new Position(4,4), queen);
    }

    @Test
    void testQueenMovesEmptyBoard() {
        List<Position> moves = queen.allowedMoves(board);
        // queen at d4 sees horizontal, vertical and diagonals: count = 27 (7 in vertical + 7 in horizontal -1 double counted?) let's just assert expected membership
        assertTrue(moves.contains(new Position(0,4))); // up
        assertTrue(moves.contains(new Position(4,7))); // right
        assertTrue(moves.contains(new Position(7,7))); // down-right diagonal
        assertTrue(moves.contains(new Position(1,1))); // up-left diagonal
    }

    @Test
    void testQueenBlockedByFriendAndCanCaptureEnemy() {
        // place friendly piece on (4,6) blocking right direction
        board.setPiece(new Position(4,6), new Pawn(Color.WHITE, new Position(4,6)));
        // place enemy on (4,2)
        board.setPiece(new Position(4,2), new Rook(Color.BLACK, new Position(4,2)));

        List<Position> moves = queen.allowedMoves(board);
        assertFalse(moves.contains(new Position(4,7))); // blocked beyond friendly pawn
        assertFalse(moves.contains(new Position(4,6))); // cannot capture own pawn
        assertTrue(moves.contains(new Position(4,2)));  // can capture black rook
    }
}
