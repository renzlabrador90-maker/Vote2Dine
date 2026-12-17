package main;

import election.IRVElectionManager;
import ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            IRVElectionManager manager = new IRVElectionManager();

            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });
    }
}
