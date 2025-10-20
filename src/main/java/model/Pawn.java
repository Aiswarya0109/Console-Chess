package model;

import input.Position;
import view.Board;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {
    public Pawn(Color color, Position pos) { super(color,pos); }
    @Override public char symbol(){ return color==Color.WHITE?'P':'p'; }

    @Override
    public List<Position> allowedMoves(Board board) {
        List<Position> res = new ArrayList<>();
        int r = position.getRow(), c = position.getCol();
        int dir = (color==Color.WHITE)?-1:1;
        // forward 1
        if(inBounds(r+dir,c) && board.getPiece(r+dir,c)==null) res.add(new Position(r+dir,c));
        // forward 2 from start
        int startRow = (color==Color.WHITE)?6:1;
        if(r==startRow && board.getPiece(r+dir,c)==null && board.getPiece(r+2*dir,c)==null) res.add(new Position(r+2*dir,c));
        // captures
        for(int dc : new int[]{-1,1}){
            int nr=r+dir, nc=c+dc;
            if(!inBounds(nr,nc)) continue;
            Piece p = board.getPiece(nr,nc);
            if(p!=null && p.getColor()!=this.color) res.add(new Position(nr,nc));
            // en passant capture square
            if(board.getEnPassantTarget()!=null) {
                Position ep = board.getEnPassantTarget();
                if(ep.getRow()==nr && ep.getCol()==nc) res.add(new Position(nr,nc));
            }
        }
        return res;
    }
}
