package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PawnTest {

    private Board board;

    @BeforeEach
    void setup() {
        board = new Board();
        // clear board
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
    }

    @Test
    void testWhitePawnForwardMoves() {
        Pawn p = new Pawn(Color.WHITE, new Position(6,4));
        board.setPiece(new Position(6,4), p);

        List<Position> moves = p.allowedMoves(board);
        // starting pawn should have two-step available
        assertTrue(moves.contains(new Position(5,4)));
        assertTrue(moves.contains(new Position(4,4)));
    }

    @Test
    void testBlackPawnForwardMoves() {
        Pawn p = new Pawn(Color.BLACK, new Position(1,4));
        board.setPiece(new Position(1,4), p);

        List<Position> moves = p.allowedMoves(board);
        assertTrue(moves.contains(new Position(2,4)));
        assertTrue(moves.contains(new Position(3,4)));
    }

    @Test
    void testPawnCapturesAndEnPassantTarget() {
        // white pawn that can capture diagonally
        Pawn white = new Pawn(Color.WHITE, new Position(4,4));
        Pawn black = new Pawn(Color.BLACK, new Position(4,5));
        board.setPiece(new Position(4,4), white);
        board.setPiece(new Position(4,5), black);

        // place an enemy piece at 3,5 (diagonal)
        board.setPiece(new Position(3,5), new Rook(Color.BLACK, new Position(3,5)));
        List<Position> moves = white.allowedMoves(board);
        assertTrue(moves.contains(new Position(3,5)));

        // test en-passant availability via Board.makeMove: black pawn two-step
        board = new Board();
        board.setupInitial();
        // white pawn from e2 to e4
        assertTrue(board.makeMove(new Position(6,4), new Position(4,4), Color.WHITE, (char)0));
        // black pawn from d7 to d5 (2 step)
        assertTrue(board.makeMove(new Position(1,3), new Position(3,3), Color.BLACK, (char)0));
        // en-passant target should be at (2,3) (row 2)
        Position ep = board.getEnPassantTarget();
        assertNotNull(ep);
    }

    @Test
    void testPawnPromotionViaBoard() {
        board = new Board();
        // clear board and place white pawn on row 1 moving to row 0
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);
        Pawn p = new Pawn(Color.WHITE, new Position(1,0));
        board.setPiece(new Position(1,0), p);
        boolean ok = board.makeMove(new Position(1,0), new Position(0,0), Color.WHITE, 'q');
        assertTrue(ok);
        Piece promoted = board.getPiece(0,0);
        assertTrue(promoted instanceof Queen);
    }
}
