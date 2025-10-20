package view;

import input.Position;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Board class covering setup, movement, check conditions,
 * castling, and cloning behavior.
 */
class BoardTest {

    private Board board;

    @BeforeEach
    void setup() {
        board = new Board();
    }

    @Test
    void testInitialSetup() {
        // White king at e1 (7,4)
        Piece whiteKing = board.getPiece(7, 4);
        assertTrue(whiteKing instanceof King);
        assertEquals(Color.WHITE, whiteKing.getColor());

        // Black queen at d8 (0,3)
        Piece blackQueen = board.getPiece(0, 3);
        assertTrue(blackQueen instanceof Queen);
        assertEquals(Color.BLACK, blackQueen.getColor());

        // Pawns lined up
        for (int c = 0; c < 8; c++) {
            assertTrue(board.getPiece(6, c) instanceof Pawn);
            assertTrue(board.getPiece(1, c) instanceof Pawn);
        }
    }

    @Test
    void testGetAndSetPiece() {
        Position pos = new Position(4, 4);
        Rook rook = new Rook(Color.WHITE, pos);
        board.setPiece(pos, rook);

        assertEquals(rook, board.getPiece(4, 4));
        assertEquals(pos, rook.getPosition());

        board.removePiece(pos);
        assertNull(board.getPiece(4, 4));
    }

    @Test
    void testFindKing() {
        Position whiteKingPos = board.findKing(Color.WHITE);
        assertEquals(new Position(7, 4), whiteKingPos);

        Position blackKingPos = board.findKing(Color.BLACK);
        assertEquals(new Position(0, 4), blackKingPos);
    }

    @Test
    void testIsSquareAttackedByPawn() {
        // Place a white pawn that attacks b5 (3,1)
        board = new Board();
        board.setPiece(new Position(4, 0), new Pawn(Color.WHITE, new Position(4, 0)));
        Position target = new Position(3, 1);
        assertTrue(board.isSquareAttacked(target, Color.WHITE));
    }

    @Test
    void testCanCastleKingSideInitially() {
        // On the initial setup castling is NOT available because pieces (knight/bishop) sit between king and rook.
        // The correct expectation is false.
        assertFalse(board.canCastleKingSide(Color.WHITE));
        assertFalse(board.canCastleQueenSide(Color.WHITE));
        assertFalse(board.canCastleKingSide(Color.BLACK));
        assertFalse(board.canCastleQueenSide(Color.BLACK));
    }

    @Test
    void testCannotCastleWhenPathBlocked() {
        // Put a bishop between king and rook
        board.setPiece(new Position(7, 5), new Bishop(Color.WHITE, new Position(7, 5)));
        assertFalse(board.canCastleKingSide(Color.WHITE));
    }

    @Test
    void testMakeMoveSimplePawnAdvance() {
        Position from = new Position(6, 4); // white pawn e2
        Position to = new Position(4, 4);   // move to e4
        boolean ok = board.makeMove(from, to, Color.WHITE, (char) 0);
        assertTrue(ok, board.getLastError());
        assertNull(board.getPiece(6, 4));
        assertTrue(board.getPiece(4, 4) instanceof Pawn);
    }

    @Test
    void testMakeMoveInvalidPiece() {
        Position from = new Position(5, 5); // empty
        Position to = new Position(4, 5);
        boolean ok = board.makeMove(from, to, Color.WHITE, (char) 0);
        assertFalse(ok);
        assertEquals("No piece at source", board.getLastError());
    }

    @Test
    void testMakeMoveWrongColor() {
        Position from = new Position(1, 0); // black pawn
        Position to = new Position(2, 0);
        boolean ok = board.makeMove(from, to, Color.WHITE, (char) 0);
        assertFalse(ok);
        assertEquals("Not your piece", board.getLastError());
    }

    @Test
    void testCopyBoardIndependence() {
        Board copy = board.copy();
        // Move a pawn on the copy
        Position from = new Position(6, 0);
        Position to = new Position(4, 0);
        copy.makeMove(from, to, Color.WHITE, (char) 0);

        // Original board should remain unchanged
        assertNotNull(board.getPiece(6, 0));
        assertNull(copy.getPiece(6, 0));
    }

    @Test
    void testIsInCheckDetection() {
        // Simplified check scenario: black king attacked by white queen
        board = new Board();
        // clear board first
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);

        board.setPiece(new Position(0, 4), new King(Color.BLACK, new Position(0, 4)));
        board.setPiece(new Position(4, 4), new Queen(Color.WHITE, new Position(4, 4)));

        assertTrue(board.isInCheck(Color.BLACK));
    }

    @Test
    void testCheckmateScenario() {
        // Simple Fool's Mate setup (start from initial)
        board = new Board();
        board.setupInitial();
        board.makeMove(new Position(6, 5), new Position(5, 5), Color.WHITE, (char) 0); // f2-f3
        board.makeMove(new Position(1, 4), new Position(3, 4), Color.BLACK, (char) 0); // e7-e5
        board.makeMove(new Position(6, 6), new Position(4, 6), Color.WHITE, (char) 0); // g2-g4
        board.makeMove(new Position(0, 3), new Position(4, 7), Color.BLACK, (char) 0); // Qd8-h4

        assertTrue(board.isInCheck(Color.WHITE));
        assertTrue(board.isCheckmate(Color.WHITE));
    }

    @Test
    void testStalemateScenario() {
        // Create a clean board and set up a classic stalemate mini-position:
        // Black king on h8 (7,7), White queen on f6 (5,5) and White king on f7 (6,5) is a typical pattern.
        board = new Board();
        // clear board
        for (int r=0;r<8;r++) for(int c=0;c<8;c++) board.setPiece(new Position(r,c), null);

        board.setPiece(new Position(7, 7), new King(Color.BLACK, new Position(7, 7)));
        board.setPiece(new Position(5, 6), new Queen(Color.WHITE, new Position(5, 6))); // Qf6
        board.setPiece(new Position(6, 5), new King(Color.WHITE, new Position(6, 5)));  // Kf7

        assertTrue(board.isStalemate(Color.BLACK));
    }
}
