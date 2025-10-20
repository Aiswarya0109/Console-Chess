package view;

import model.Player;
import model.Color;

public class ConsoleView {
    public void displayPlayerStatus(Player p) {
        System.out.println(p.getName() + " (" + (p.getColor()==Color.WHITE?"White":"Black") + ")");
    }

    public void displayMessage(String s) {
        System.out.println(s);
    }
}
