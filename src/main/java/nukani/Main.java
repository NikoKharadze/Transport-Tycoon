package nukani;

import nukani.controller.GameController;
import nukani.model.simulation.GameState;
import nukani.view.EntryMenuPanel;
import nukani.view.MainGamePanel;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        UIManager.put("Button.arc", 999);
        UIManager.put("Component.arc", 999);
        com.formdev.flatlaf.FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("NUKANI Transport Company");
            frame.setSize(1024, 768);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            GameController controller = new GameController();

            MainGamePanel[] panelHolder = {null};
            EntryMenuPanel[] entryMenuHolder = {null};

            controller.getEngine().addTickListener(() -> {
                if (panelHolder[0] != null) {
                    double currentCapitalVal = controller.getEconomy().getCapital();
                    panelHolder[0].updateCapital(currentCapitalVal);
                    panelHolder[0].repaint();
                }
            });

            javax.swing.Timer animTimer = new javax.swing.Timer(16, e -> {
                controller.getVehicleManager().updateAllAnimations();
                if (panelHolder[0] != null) panelHolder[0].repaint();
            });
            animTimer.start();

            EntryMenuPanel entryMenu = new EntryMenuPanel(
                controller.getSaveManagerr(),
                (playerName) -> {
                    controller.setPlayerNamee(playerName);
                    controller.startNewGame();
                    MainGamePanel newPanel = new MainGamePanel(
                        controller.getMap(),
                        controller.getEconomy(),
                        controller.getEngine(),
                        controller.getRoadManager(),
                        controller.getVehicleManager(),
                        controller
                    );
                    panelHolder[0] = newPanel;

                    newPanel.setOnMenuOpen(() -> {
                        Object[] menuOptions = {"Save Game", "Load Game", "Exit to Menu", "Cancel"};
                        int choice = JOptionPane.showOptionDialog(
                            frame,
                            "What would you like to do?",
                            "Game Menu",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            menuOptions,
                            menuOptions[3]
                        );

                        if (choice == 0) {
                            GameState stateToSave = controller.buildGameStatee();
                            String pName = controller.getPlayerNamee() != null ? controller.getPlayerNamee() : "Player";
                            controller.getSaveManagerr().saveGame(stateToSave, pName);
                            JOptionPane.showMessageDialog(frame, "Game Saved!", "Save", JOptionPane.INFORMATION_MESSAGE);
                        } else if (choice == 1) {
                            String pName = controller.getPlayerNamee() != null ? controller.getPlayerNamee() : "Player";
                            GameState loadedState = controller.getSaveManagerr().loadGame(pName);
                            if (loadedState != null) {
                                controller.restoreGameStatee(loadedState);
                                int vCntTmp = loadedState.vehicleSnapshots.size();
                                if (panelHolder[0] != null) panelHolder[0].repaint();
                                JOptionPane.showMessageDialog(frame, "Game Loaded! Vehicles restored: " + vCntTmp, "Load", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(frame, "Could not load save file!", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else if (choice == 2) {
                            controller.getEngine().pause();
                            panelHolder[0] = null;
                            frame.setContentPane(entryMenuHolder[0]);
                            frame.revalidate();
                            frame.repaint();
                        }
                    });

                    frame.setContentPane(newPanel);
                    frame.revalidate();
                    frame.repaint();
                },
                (playerName) -> {
                    controller.setPlayerNamee(playerName);
                    controller.startNewGame();
                    GameState loadedState = controller.getSaveManagerr().loadGame(playerName);
                    if (loadedState != null) {
                        controller.restoreGameStatee(loadedState);
                        int restoredCntTmp = loadedState.vehicleSnapshots.size();
                        JOptionPane.showMessageDialog(frame, "Game Loaded! Vehicles restored: " + restoredCntTmp, "Load", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(frame, "Could not load save for " + playerName + ". Starting fresh.");
                    }
                    MainGamePanel newPanel = new MainGamePanel(
                        controller.getMap(),
                        controller.getEconomy(),
                        controller.getEngine(),
                        controller.getRoadManager(),
                        controller.getVehicleManager(),
                        controller
                    );
                    panelHolder[0] = newPanel;

                    newPanel.setOnMenuOpen(() -> {
                        Object[] menuOptions = {"Save Game", "Load Game", "Exit to Menu", "Cancel"};
                        int choice = JOptionPane.showOptionDialog(
                            frame,
                            "What would you like to do?",
                            "Game Menu",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.PLAIN_MESSAGE,
                            null,
                            menuOptions,
                            menuOptions[3]
                        );

                        if (choice == 0) {
                            GameState stateToSave = controller.buildGameStatee();
                            String pName = controller.getPlayerNamee() != null ? controller.getPlayerNamee() : "Player";
                            controller.getSaveManagerr().saveGame(stateToSave, pName);
                            JOptionPane.showMessageDialog(frame, "Game Saved!", "Save", JOptionPane.INFORMATION_MESSAGE);
                        } else if (choice == 1) {
                            String pName = controller.getPlayerNamee() != null ? controller.getPlayerNamee() : "Player";
                            GameState loadedState2 = controller.getSaveManagerr().loadGame(pName);
                            if (loadedState2 != null) {
                                controller.restoreGameStatee(loadedState2);
                                int vCntTmp2 = loadedState2.vehicleSnapshots.size();
                                if (panelHolder[0] != null) panelHolder[0].repaint();
                                JOptionPane.showMessageDialog(frame, "Game Loaded! Vehicles restored: " + vCntTmp2, "Load", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(frame, "Could not load save file!", "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else if (choice == 2) {
                            controller.getEngine().pause();
                            panelHolder[0] = null;
                            frame.setContentPane(entryMenuHolder[0]);
                            frame.revalidate();
                            frame.repaint();
                        }
                    });

                    frame.setContentPane(newPanel);
                    frame.revalidate();
                    frame.repaint();
                },
                () -> System.exit(0)
            );

            entryMenuHolder[0] = entryMenu;
            frame.setContentPane(entryMenu);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
