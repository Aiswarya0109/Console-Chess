package view;

import input.Position;
import model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Central Board logic: stores pieces, en-passant target, move application, check/checkmate/stalemate,
 * castling rules, promotion handling.
 */
public class Board {
    @SuppressWarnings("FieldMayBeFinal")
    private Piece[][] board = new Piece[8][8];
    private Position enPassantTarget = null; // square where en-passant capture lands
    private String lastError = null;

    public Board() { setupInitial(); }

    public Piece getPiece(int r, int c) { return board[r][c]; }
    public Piece getPiece(Position p) { return board[p.getRow()][p.getCol()]; }

    public Position getEnPassantTarget() { return enPassantTarget; }

    public void setPiece(Position p, Piece piece) {
        board[p.getRow()][p.getCol()] = piece;
        if(piece!=null) piece.setPosition(p);
    }
    public void removePiece(Position p) { board[p.getRow()][p.getCol()] = null; }

    // initial pieces
    public void setupInitial() {
        // clear
        for(int r=0;r<8;r++) for(int c=0;c<8;c++) board[r][c]=null;
        // pawns
        for(int c=0;c<8;c++){
            setPiece(new Position(6,c), new Pawn(Color.WHITE, new Position(6,c)));
            setPiece(new Position(1,c), new Pawn(Color.BLACK, new Position(1,c)));
        }
        // rooks
        setPiece(new Position(7,0), new Rook(Color.WHITE, new Position(7,0)));
        setPiece(new Position(7,7), new Rook(Color.WHITE, new Position(7,7)));
        setPiece(new Position(0,0), new Rook(Color.BLACK, new Position(0,0)));
        setPiece(new Position(0,7), new Rook(Color.BLACK, new Position(0,7)));
        // knights
        setPiece(new Position(7,1), new Knight(Color.WHITE, new Position(7,1)));
        setPiece(new Position(7,6), new Knight(Color.WHITE, new Position(7,6)));
        setPiece(new Position(0,1), new Knight(Color.BLACK, new Position(0,1)));
        setPiece(new Position(0,6), new Knight(Color.BLACK, new Position(0,6)));
        // bishops
        setPiece(new Position(7,2), new Bishop(Color.WHITE, new Position(7,2)));
        setPiece(new Position(7,5), new Bishop(Color.WHITE, new Position(7,5)));
        setPiece(new Position(0,2), new Bishop(Color.BLACK, new Position(0,2)));
        setPiece(new Position(0,5), new Bishop(Color.BLACK, new Position(0,5)));
        // queens
        setPiece(new Position(7,3), new Queen(Color.WHITE, new Position(7,3)));
        setPiece(new Position(0,3), new Queen(Color.BLACK, new Position(0,3)));
        // kings
        setPiece(new Position(7,4), new King(Color.WHITE, new Position(7,4)));
        setPiece(new Position(0,4), new King(Color.BLACK, new Position(0,4)));

        enPassantTarget = null;
    }

    // Print board
    public void display() {
    final String RESET = "\u001B[0m";
    final String SAPPHIRE_BG = "\u001B[44m";  // sapphire blue
    final String WHITE_BG = "\u001B[48;2;240;240;240m";
    final String BLACK_TEXT = "\u001B[30m";

    System.out.println("\n            ♙  CHESS BOARD GAME  ♜");
    System.out.println("       a    b    c    d    e    f    g    h");

    for (int r = 0; r < 8; r++) {
        for (int line = 0; line < 3; line++) {
            if (line == 1) System.out.print(" " + (8 - r) + " ");
            else System.out.print("   ");

            for (int c = 0; c < 8; c++) {
                Piece p = board[r][c];
                boolean isWhiteSquare = (r + c) % 2 == 0;
                String bg = isWhiteSquare ? WHITE_BG : SAPPHIRE_BG;

                if (line == 1 && p != null) {
                    String pieceLetter = getPieceLetter(p);
                    String colorCode = (p.getColor() == Color.WHITE) ? BLACK_TEXT : "\u001B[37m"; // White pieces in black text, black pieces in white
                    System.out.print(bg + "  " + colorCode + pieceLetter + bg + "  " + RESET);
                } else {
                    System.out.print(bg + "     " + RESET);
                }
            }

            if (line == 1) System.out.println(" " + (8 - r));
            else System.out.println();
        }
    }
    System.out.println("       a    b    c    d    e    f    g    h\n");
}

// Helper: get piece initial
private String getPieceLetter(Piece p) {
    if (p instanceof King) return "K";
    if (p instanceof Queen) return "Q";
    if (p instanceof Rook) return "R";
    if (p instanceof Bishop) return "B";
    if (p instanceof Knight) return "N";
    if (p instanceof Pawn) return "P";
    return " "; // empty
}


    public String getLastError() { return lastError; }

    /** Check whether a square is attacked by the given color */
    public boolean isSquareAttacked(Position sq, Color attacker) {
        for(int r=0;r<8;r++) for(int c=0;c<8;c++){
            Piece p = board[r][c];
            if(p==null || p.getColor()!=attacker) continue;
            List<Position> moves = p.allowedMoves(this);
            // Special-case pawn attack squares: pawn.allowedMoves already includes ep and forward; but for attack detection we need diagonals
            if(p instanceof Pawn){
                int dir = (p.getColor()==Color.WHITE)?-1:1;
                int pr = r+dir;
                for(int dc : new int[]{-1,1}){
                    int pc = c+dc;
                    if(pr>=0 && pr<8 && pc>=0 && pc<8){
                        if(pr==sq.getRow() && pc==sq.getCol()) return true;
                    }
                }
            } else {
                for(Position mv : moves){
                    if(mv.equals(sq)) return true;
                }
            }
        }
        return false;
    }

    /** Find king position for color */
    public Position findKing(Color color) {
        for(int r=0;r<8;r++) for(int c=0;c<8;c++){
            Piece p = board[r][c];
            if(p instanceof King && p.getColor()==color) return new Position(r,c);
        }
        return null;
    }

    public boolean isInCheck(Color color) {
        Position king = findKing(color);
        if(king==null) return false;
        return isSquareAttacked(king, color.opposite());
    }

    // Castling availability check (ensures path is clear and not attacked)
    public boolean canCastleKingSide(Color color) {
        int r = (color==Color.WHITE)?7:0;
        Piece k = board[r][4];
        Piece rook = board[r][7];
        if(!(k instanceof King) || k.hasMoved()) return false;
        if(!(rook instanceof Rook) || rook.hasMoved()) return false;
        if(board[r][5]!=null || board[r][6]!=null) return false;
        // king not in check and path not attacked
        if(isInCheck(color)) return false;
        if(isSquareAttacked(new Position(r,5), color.opposite())) return false;
        if(isSquareAttacked(new Position(r,6), color.opposite())) return false;
        return true;
    }
    public boolean canCastleQueenSide(Color color) {
        int r = (color==Color.WHITE)?7:0;
        Piece k = board[r][4];
        Piece rook = board[r][0];
        if(!(k instanceof King) || k.hasMoved()) return false;
        if(!(rook instanceof Rook) || rook.hasMoved()) return false;
        if(board[r][1]!=null || board[r][2]!=null || board[r][3]!=null) return false;
        if(isInCheck(color)) return false;
        if(isSquareAttacked(new Position(r,3), color.opposite())) return false;
        if(isSquareAttacked(new Position(r,2), color.opposite())) return false;
        return true;
    }

    /**
     * Apply a move from -> to for a player color.
     * promotionChoice: 'q','r','b','n' or 0 for default queen.
     */
    public boolean makeMove(Position from, Position to, Color playerColor, char promotionChoice) {
        lastError = null;
        Piece p = getPiece(from);
        if(p==null) { lastError = "No piece at source"; return false; }
        if(p.getColor()!=playerColor) { lastError = "Not your piece"; return false; }

        // Check target inside board
        if(to.getRow()<0 || to.getRow()>7 || to.getCol()<0 || to.getCol()>7) { lastError="Invalid target"; return false; }

        // Is to in pseudo-legal moves?
        List<Position> allowed = p.allowedMoves(this);
        boolean contains=false;
        for(Position pos: allowed) if(pos.equals(to)) { contains=true; break; }
        if(!contains) { lastError = "Piece cannot move like that"; return false; }

        // Handle special: castling
        if(p instanceof King && Math.abs(to.getCol()-from.getCol())==2) {
            // king-side
            if(to.getCol()>from.getCol()) {
                if(!canCastleKingSide(playerColor)) { lastError="Cannot castle king-side"; return false; }
                // perform castle: move king and rook
                Piece rook = getPiece(from.getRow(),7);
                Position rookDest = new Position(from.getRow(),5);
                setPiece(to,p); setPiece(from,null);
                setPiece(rookDest, rook); setPiece(new Position(from.getRow(),7), null);
                p.setMoved(true); if(rook!=null) rook.setMoved(true);
            } else {
                if(!canCastleQueenSide(playerColor)) { lastError="Cannot castle queen-side"; return false; }
                Piece rook = getPiece(from.getRow(),0);
                Position rookDest = new Position(from.getRow(),3);
                setPiece(to,p); setPiece(from,null);
                setPiece(rookDest, rook); setPiece(new Position(from.getRow(),0), null);
                p.setMoved(true); if(rook!=null) rook.setMoved(true);
            }
            enPassantTarget = null;
            // validate king not left in check (should be already prevented by canCastle checks)
            if(isInCheck(playerColor)) { lastError="Move leaves king in check"; return false; }
            return true;
        }

        // handle en-passant capture on execution
        boolean didEnPassantCapture = false;
        Piece captured = getPiece(to);
        if(p instanceof Pawn && enPassantTarget!=null && to.equals(enPassantTarget) && captured==null && from.getCol()!=to.getCol()){
            // capture the pawn behind enPassantTarget
            int capturedRow = from.getRow();
            if(p.getColor()==Color.WHITE) capturedRow = to.getRow()+1;
            else capturedRow = to.getRow()-1;
            Position capPos = new Position(capturedRow, to.getCol());
            captured = getPiece(capPos);
            removePiece(capPos);
            didEnPassantCapture = true;
        }

        // Make the move on a copy to ensure king safety
        // We do a quick simulate: perform move, test isInCheck, undo if invalid
        Piece originalDest = getPiece(to);
        Position originalFrom = from;
        Piece moving = p;
        // execute
        setPiece(to, moving);
        setPiece(from, null);

        // set moved flag temporally to true for validation
        boolean oldMoved = moving.hasMoved();
        moving.setMoved(true);

        // handle two-square pawn move -> set en passant target
        Position oldEnPassant = enPassantTarget;
        enPassantTarget = null;
        if(moving instanceof Pawn && Math.abs(to.getRow() - from.getRow())==2) {
            int dir = (moving.getColor()==Color.WHITE)?-1:1;
            enPassantTarget = new Position(from.getRow() + dir, from.getCol());
        }

        // Promotion handling (if pawn reaches last rank)
        if(moving instanceof Pawn && (to.getRow()==0 || to.getRow()==7)) {
            char ch = Character.toLowerCase(promotionChoice==0?'q':promotionChoice);
            Piece promoted;
            switch(ch){
                case 'r': promoted = new Rook(moving.getColor(), to); break;
                case 'b': promoted = new Bishop(moving.getColor(), to); break;
                case 'n': promoted = new Knight(moving.getColor(), to); break;
                default: promoted = new Queen(moving.getColor(), to); break;
            }
            setPiece(to, promoted);
        }

        // If our king is in check after this move, undo and reject
        if(isInCheck(playerColor)) {
            // undo
            setPiece(from, moving);
            setPiece(to, originalDest);
            moving.setMoved(oldMoved);
            enPassantTarget = oldEnPassant;
            // if en-passant capture removed a pawn, restore it
            if(didEnPassantCapture && captured!=null) {
                // captured pawn position:
                int capRow = (playerColor==Color.WHITE)?to.getRow()+1:to.getRow()-1;
                setPiece(new Position(capRow,to.getCol()), captured);
            }
            lastError = "Move leaves your King in check!";
            return false;
        }

        // success: clear lastError
        lastError = null;
        return true;
    }

    /** List all legal moves for a color (considers check) */
    public List<String> allLegalMoves(Color color) {
        List<String> moves = new ArrayList<>();
        for(int r=0;r<8;r++) for(int c=0;c<8;c++){
            Piece p = board[r][c];
            if(p==null || p.getColor()!=color) continue;
            List<Position> cand = p.allowedMoves(this);
            for(Position to : cand){
                // need to simulate for king safety and promotion variants
                // We'll try with 'q' as a default for promotions (but return other suffixes too)
                Position from = new Position(r,c);
                // For pawn promotions add each suffix
                if(p instanceof Pawn && (to.getRow()==0 || to.getRow()==7)){
                    for(char ch : new char[]{'q','r','b','n'}){
                        Board copy = copy();
                        boolean ok = copy.makeMove(from,to,color,ch);
                        if(ok) moves.add(from.toString()+to.toString()+ch);
                    }
                } else {
                    Board copy = copy();
                    boolean ok = copy.makeMove(from,to,color,(char)0);
                    if(ok) moves.add(from.toString()+to.toString());
                }
            }
        }
        return moves;
    }

    /** Shallow-ish copy of board to simulate moves */
    public Board copy() {
        Board b = new Board();
        b.enPassantTarget = (this.enPassantTarget==null)?null:new Position(this.enPassantTarget.getRow(), this.enPassantTarget.getCol());
        // clear and copy pieces
        for(int r=0;r<8;r++) for(int c=0;c<8;c++) b.board[r][c] = null;
        for(int r=0;r<8;r++){
            for(int c=0;c<8;c++){
                Piece p = this.board[r][c];
                if(p==null) continue;
                Position pos = new Position(r,c);
                Piece np;
                if(p instanceof King) np = new King(p.getColor(), pos);
                else if(p instanceof Queen) np = new Queen(p.getColor(), pos);
                else if(p instanceof Rook) np = new Rook(p.getColor(), pos);
                else if(p instanceof Bishop) np = new Bishop(p.getColor(), pos);
                else if(p instanceof Knight) np = new Knight(p.getColor(), pos);
                else if(p instanceof Pawn) np = new Pawn(p.getColor(), pos);
                else np = null;
                if(np!=null) {
                    np.setMoved(p.hasMoved());
                    b.board[r][c] = np;
                }
            }
        }
        return b;
    }

    // Checkmate: player to move has no legal moves and is in check
    public boolean isCheckmate(Color color) {
        List<String> moves = allLegalMoves(color);
        return moves.isEmpty() && isInCheck(color);
    }

    // Stalemate: no legal moves and not in check
    public boolean isStalemate(Color color) {
        List<String> moves = allLegalMoves(color);
        return moves.isEmpty() && !isInCheck(color);
    }
}
