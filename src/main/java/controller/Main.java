package controller;

import input.Position;
import model.*;
import view.*;

import java.util.List;
import java.util.Scanner;

/**
 * Main entrypoint. Console-based play between two players.
 * Move format: e2e4 or e7e8q (promotion suffix q/r/b/n)
 */
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ConsoleView view = new ConsoleView();
        Board board = new Board();

        System.out.print("White name (Enter for 'White'): ");
        String wn = sc.nextLine().trim();
        System.out.print("Black name (Enter for 'Black'): ");
        String bn = sc.nextLine().trim();
        Player white = new Player(wn, Color.WHITE);
        Player black = new Player(bn, Color.BLACK);

        // --- Mood trackers ---
        EmotionTracker whiteTracker = new EmotionTracker();
        EmotionTracker blackTracker = new EmotionTracker();

        Color turn = Color.WHITE;
        board.display();

        while(true){
            Player cur = turn==Color.WHITE ? white : black;
            view.displayMessage(cur.getName() + "'s move (" + (turn==Color.WHITE?"White":"Black") + "). Enter move or quit:");
            String line = sc.nextLine().trim();
            if(line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("q")) { view.displayMessage("Goodbye"); return; }
            //if(line.equalsIgnoreCase("board")) { board.display(); continue; }
            if(line.equalsIgnoreCase("moves")) {
                List<String> moves = board.allLegalMoves(turn);
                if(moves.isEmpty()) view.displayMessage("No legal moves");
                else view.displayMessage(String.join(" ", moves));
                continue;
            }
            line = line.replaceAll("\\s+","");
            if(line.length()<4) { view.displayMessage("Bad input"); continue; }
            char promo = 0;
            if(line.length()==5) { promo = line.charAt(4); line = line.substring(0,4); }
            String sfrom = line.substring(0,2), sto = line.substring(2,4);
            Position from, to;
            try {
                from = Position.fromAlgebraic(sfrom);
                to = Position.fromAlgebraic(sto);
            } catch(Exception ex) { view.displayMessage("Bad coordinates: " + ex.getMessage()); continue; }

            Piece p = board.getPiece(from);
            if(p==null) { view.displayMessage("No piece at " + sfrom); continue; }
            if(p.getColor()!=turn) { view.displayMessage("Not your piece"); continue; }

            // If pawn promotion and no suffix provided, ask
            if(p instanceof Pawn && (to.getRow()==0 || to.getRow()==7) && promo==0){
                System.out.print("Promote to (q/r/b/n) [q]: ");
                String c = sc.nextLine().trim();
                if(c.length()>0) promo = c.charAt(0); else promo = 'q';
            }

            boolean ok = board.makeMove(from, to, turn, promo);
            if(!ok) {
                view.displayMessage("Illegal move: " + board.getLastError());
                continue;
            }

            board.display();

            // --- Update moods ---
            if(turn == Color.WHITE) whiteTracker.updateMood(1);
            else blackTracker.updateMood(1);

            view.displayMessage(white.getName() + "'s mood: " + whiteTracker.getStatus());
            view.displayMessage(black.getName() + "'s mood: " + blackTracker.getStatus());

            // check for mate/stalemate
            Color next = turn.opposite();
            if(board.isCheckmate(next)) {
                view.displayMessage("Checkmate! " + cur.getName() + " (" + (turn==Color.WHITE?"White":"Black") + ") wins.");
                return;
            }
            if(board.isStalemate(next)) {
                view.displayMessage("Stalemate. Draw.");
                return;
            }

            turn = next;
        }
    }
}
