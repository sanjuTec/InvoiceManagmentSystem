package app;

import ui.MainFrame;

public class Main {
    public static void main(String[] args) {
        DBConnection.testConnection();
        new MainFrame();
    }
}
