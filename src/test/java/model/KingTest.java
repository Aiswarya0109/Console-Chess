package model;

import input.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class KingTest {

    private Board board;
    private King whiteKing;
    private King blackKing;

    @BeforeEach
    void setup() {
        board = new Board();
        // Clear the board manually for isolated tests
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                board.setPiece(new Position(r, c), null);
            }
        }

        whiteKing = new King(Color.WHITE, new Position(7, 4));
        blackKing = new King(Color.BLACK, new Position(0, 4));

        board.setPiece(new Position(7, 4), whiteKing);
        board.setPiece(new Position(0, 4), blackKing);
    }

    @Test
    void testSymbol() {
        assertEquals('K', whiteKing.symbol());
        assertEquals('k', blackKing.symbol());
    }

    @Test
    void testKingBasicMoves() {
        List<Position> moves = whiteKing.allowedMoves(board);
        assertTrue(moves.size() <= 8);
        assertTrue(moves.contains(new Position(6, 4))); // forward
        assertTrue(moves.contains(new Position(6, 5))); // diagonal
    }

    @Test
    void testKingBlockedByOwnPieces() {
        // Surround the king with friendly pieces (with bounds check before creating Position)
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = 7 + dr;
                int nc = 4 + dc;
                if (nr >= 0 && nr < 8 && nc >= 0 && nc < 8) {
                    Position pos = new Position(nr, nc);
                    board.setPiece(pos, new Pawn(Color.WHITE, pos));
                }
            }
        }

        List<Position> moves = whiteKing.allowedMoves(board);
        assertTrue(moves.isEmpty(), "King should have no legal moves when surrounded by friendly pieces");
    }

    @Test
    void testKingCanCaptureOpponent() {
        Position enemyPos = new Position(6, 4);
        board.setPiece(enemyPos, new Pawn(Color.BLACK, enemyPos));

        List<Position> moves = whiteKing.allowedMoves(board);
        assertTrue(moves.contains(enemyPos), "King should be able to capture opponent piece");
    }

    @Test
    void testKingCastlingMoves() {
        Rook rook = new Rook(Color.WHITE, new Position(7, 7));
        board.setPiece(new Position(7, 7), rook);

        whiteKing.setMoved(false);
        rook.setMoved(false);

        board.setPiece(new Position(7, 5), null);
        board.setPiece(new Position(7, 6), null);

        List<Position> moves = whiteKing.allowedMoves(board);
        assertTrue(moves.contains(new Position(7, 6)), "King-side castling should be allowed");
    }

    @Test
    void testKingNotAllowedToCastleIfMoved() {
        whiteKing.setMoved(true);

        Rook rook = new Rook(Color.WHITE, new Position(7, 7));
        board.setPiece(new Position(7, 7), rook);

        List<Position> moves = whiteKing.allowedMoves(board);
        assertFalse(moves.contains(new Position(7, 6)), "King cannot castle after moving");
    }
}
