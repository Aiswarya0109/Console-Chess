package model;

import input.Position;
import view.Board;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {
    public Bishop(Color color, Position pos) { super(color,pos); }
    @Override public char symbol(){ return color==Color.WHITE?'B':'b'; }

    @Override
    public List<Position> allowedMoves(Board board) {
        List<Position> res = new ArrayList<>();
        int r = position.getRow(), c = position.getCol();
        int[] dr = {-1,-1,1,1}, dc = {-1,1,-1,1};
        for(int i=0;i<4;i++){
            int nr=r+dr[i], nc=c+dc[i];
            while(inBounds(nr,nc)){
                Piece p = board.getPiece(nr,nc);
                if(p==null) res.add(new Position(nr,nc));
                else {
                    if(p.getColor()!=this.color) res.add(new Position(nr,nc));
                    break;
                }
                nr+=dr[i]; nc+=dc[i];
            }
        }
        return res;
    }
}
