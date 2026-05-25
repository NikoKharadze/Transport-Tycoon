package nukani.view;

import nukani.model.simulation.SaveManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.Consumer;

public class EntryMenuPanel extends JPanel {

    public EntryMenuPanel(SaveManager saveManagerr,
                          Consumer<String> onNewGame,
                          Consumer<String> onLoadGame,
                          Runnable onExit) {
        setBackground(new Color(15, 15, 30));
        setLayout(new BorderLayout());

        JPanel northPnl = new JPanel();
        northPnl.setOpaque(false);
        northPnl.setLayout(new BoxLayout(northPnl, BoxLayout.Y_AXIS));
        northPnl.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));

        JLabel title = new JLabel("NUKANI", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Transport Company", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitle.setForeground(new Color(140, 140, 160));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        northPnl.add(title);
        northPnl.add(Box.createRigidArea(new Dimension(0, 6)));
        northPnl.add(subtitle);
        add(northPnl, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2));
        centerPanel.setOpaque(false);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JButton newGameButton = makeButton("NEW GAME");
        JButton loadGameButton = makeButton("LOAD GAME");
        JButton exitGameButton = makeButton("EXIT GAME");

        newGameButton.addActionListener(e -> {
            String nameInput = JOptionPane.showInputDialog(EntryMenuPanel.this,
                "Enter your name:", "New Game", JOptionPane.PLAIN_MESSAGE);
            if (nameInput == null || nameInput.trim().isEmpty()) return;
            String playerName = nameInput.trim();

            if (saveManagerr.saveExists(playerName)) {
                Object[] opts = {"Start Fresh", "Load Save"};
                int choice = JOptionPane.showOptionDialog(EntryMenuPanel.this,
                    "Welcome back " + playerName + "! Start fresh or load your save?",
                    "Welcome Back",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opts, opts[0]);
                if (choice == 0) {
                    onNewGame.accept(playerName);
                } else if (choice == 1) {
                    onLoadGame.accept(playerName);
                }
            } else {
                onNewGame.accept(playerName);
            }
        });

        loadGameButton.addActionListener(e -> {
            String[] saves = saveManagerr.listAllSaves();
            if (saves == null || saves.length == 0) {
                JOptionPane.showMessageDialog(EntryMenuPanel.this, "No saved games found.");
                return;
            }
            String[] displayItems = new String[saves.length];
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            for (int i = 0; i < saves.length; i++) {
                long modTime = new File(saves[i] + "_save.dat").lastModified();
                displayItems[i] = saves[i] + "  [" + sdf.format(new Date(modTime)) + "]";
            }
            JList<String> saveList = new JList<>(displayItems);
            saveList.setBackground(new Color(25, 25, 45));
            saveList.setForeground(Color.WHITE);
            saveList.setFont(new Font("Monospaced", Font.PLAIN, 12));
            saveList.setSelectedIndex(0);
            JScrollPane scrollTmp = new JScrollPane(saveList);
            scrollTmp.setPreferredSize(new Dimension(320, 160));
            int res = JOptionPane.showConfirmDialog(EntryMenuPanel.this,
                scrollTmp, "Load Game", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res == JOptionPane.OK_OPTION && saveList.getSelectedIndex() >= 0) {
                onLoadGame.accept(saves[saveList.getSelectedIndex()]);
            }
        });

        exitGameButton.addActionListener(e -> onExit.run());

        buttonPanel.add(Box.createVerticalGlue());
        buttonPanel.add(newGameButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        buttonPanel.add(loadGameButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        buttonPanel.add(exitGameButton);
        buttonPanel.add(Box.createVerticalGlue());

        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBackground(new Color(20, 20, 40));
        previewPanel.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 40));

        JLabel savesTitle = new JLabel("  Saved Games");
        savesTitle.setForeground(Color.WHITE);
        savesTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        savesTitle.setBorder(BorderFactory.createEmptyBorder(8, 0, 6, 0));

        String[] existingSaves = saveManagerr.listAllSaves();
        DefaultListModel<String> saveListModel = new DefaultListModel<>();
        if (existingSaves.length == 0) {
            saveListModel.addElement("No saves yet");
        } else {
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            for (String saveName : existingSaves) {
                long modTime = new File(saveName + "_save.dat").lastModified();
                saveListModel.addElement(saveName + "  [" + sdf2.format(new Date(modTime)) + "]");
            }
        }
        JList<String> savesList = new JList<>(saveListModel);
        savesList.setBackground(new Color(25, 25, 45));
        savesList.setForeground(Color.WHITE);
        savesList.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane savesScroll = new JScrollPane(savesList);
        savesScroll.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 80)));
        savesScroll.getViewport().setBackground(new Color(25, 25, 45));

        previewPanel.add(savesTitle, BorderLayout.NORTH);
        previewPanel.add(savesScroll, BorderLayout.CENTER);

        centerPanel.add(buttonPanel);
        centerPanel.add(previewPanel);

        add(centerPanel, BorderLayout.CENTER);

        JPanel southPnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPnl.setOpaque(false);
        JLabel versionLbl = new JLabel("v1.0 - Team 5");
        versionLbl.setForeground(new Color(80, 80, 100));
        versionLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        southPnl.add(versionLbl);
        add(southPnl, BorderLayout.SOUTH);
    }

    private JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(30, 30, 60));
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(200, 50));
        button.setMaximumSize(new Dimension(200, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(60, 60, 120));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(30, 30, 60));
            }
        });
        return button;
    }
}
