package model;

import input.Position;
import view.Board;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    public King(Color color, Position pos) { super(color,pos); }

    @Override
    public char symbol() { return color==Color.WHITE ? 'K' : 'k'; }

    @Override
    public List<Position> allowedMoves(Board board) {
        List<Position> res = new ArrayList<>();
        int r = position.getRow(), c = position.getCol();
        for(int dr=-1; dr<=1; dr++){
            for(int dc=-1; dc<=1; dc++){
                if(dr==0 && dc==0) continue;
                int nr=r+dr, nc=c+dc;
                if(!inBounds(nr,nc)) continue;
                Piece p = board.getPiece(nr,nc);
                if(p==null || p.getColor()!=this.color) res.add(new Position(nr,nc));
            }
        }
        // Castling (pseudo-legal; final legality checked by Board when applying move)
        if(!hasMoved) {
            // king side
            if(board.canCastleKingSide(color)) {
                int rk = color==Color.WHITE?7:0;
                res.add(new Position(rk,6));
            }
            // queen side
            if(board.canCastleQueenSide(color)) {
                int rk = color==Color.WHITE?7:0;
                res.add(new Position(rk,2));
            }
        }
        return res;
    }
}
