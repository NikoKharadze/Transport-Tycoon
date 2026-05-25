package nukani.view;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import nukani.model.simulation.Vehicle;
import nukani.model.simulation.VehicleManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class VehiclePurchaseDialog extends JDialog {

    private VehicleManager vm;
    private EconomyManager eco;

    public VehiclePurchaseDialog(JFrame parent, VehicleManager vm, EconomyManager eco, nukani.model.map.Map gameMap) {
        super(parent, "VEHICLE DEALERSHIP", true);
        this.vm = vm;
        this.eco = eco;
        setSize(700, 500);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(15, 15, 30));

        JPanel mainPnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        mainPnl.setBackground(new Color(15, 15, 30));
        mainPnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainPnl.add(makeCard("Coal Truck",        800,  10, 2, 0.8,  Good.coal(),       new Color(60, 60, 60)));
        mainPnl.add(makeCard("Heavy Coal Hauler", 2000, 30, 4, 2.0,  Good.coal(),       new Color(35, 35, 35)));
        mainPnl.add(makeCard("Timber Truck",      900,  10, 2, 0.9,  Good.timber(),     new Color(34, 120, 34)));
        mainPnl.add(makeCard("Iron Freighter",    1200, 15, 3, 1.2,  Good.iron(),       new Color(139, 90, 43)));
        mainPnl.add(makeCard("Steel Hauler",      2200, 20, 3, 2.2,  Good.steel(),      new Color(180, 180, 190)));
        mainPnl.add(makeCard("City Bus",          1500, 20, 2, 1.5,  Good.passengers(), new Color(30, 100, 220)));
        mainPnl.add(makeCard("Express Coach",     3000, 40, 1, 3.0,  Good.passengers(), new Color(20, 60, 170)));

        add(mainPnl);
    }

    private JPanel makeCard(String vehicleName, int price, int cap, int spd, double maint, Good cargo, Color iconColor) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(new Color(30, 30, 55));
        card.setBorder(new LineBorder(new Color(60, 60, 100), 1));
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(60, 60, 100), 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));

        JPanel iconPnl = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int w = getWidth(), h = getHeight();
                g.setColor(iconColor);
                g.fillRoundRect(8, 5, w - 16, h - 10, 8, 8);
                g.setColor(iconColor.darker());
                g.drawRoundRect(8, 5, w - 16, h - 10, 8, 8);
                g.setColor(new Color(200, 200, 200));
                g.fillOval(10, h - 12, 8, 8);
                g.fillOval(w - 18, h - 12, 8, 8);
            }
        };
        iconPnl.setBackground(new Color(20, 20, 45));
        iconPnl.setPreferredSize(new Dimension(0, 50));

        JPanel textArea = new JPanel();
        textArea.setLayout(new BoxLayout(textArea, BoxLayout.Y_AXIS));
        textArea.setOpaque(false);

        JLabel nameLbl = new JLabel(vehicleName);
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 13));

        JLabel statsLbl = new JLabel(
            "<html><font color='#aaaacc'>Speed: " + spd + " ticks/move &nbsp; Cap: " + cap
            + " units<br>Maint: $" + maint + "/tick &nbsp; Cargo: " + cargo.getName() + "</font></html>"
        );
        statsLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));

        JLabel priceLbl = new JLabel("$" + price);
        priceLbl.setForeground(new Color(80, 220, 80));
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel errLbl = new JLabel(" ");
        errLbl.setForeground(new Color(230, 60, 60));
        errLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));

        JButton buyBtn = new JButton("BUY");
        buyBtn.setBackground(new Color(50, 55, 75));
        buyBtn.setForeground(Color.WHITE);
        buyBtn.setFocusPainted(false);
        buyBtn.setOpaque(true);
        buyBtn.setBorderPainted(false);
        buyBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        buyBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buyBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { buyBtn.setBackground(new Color(70, 75, 100)); }
            public void mouseExited(java.awt.event.MouseEvent e) { buyBtn.setBackground(new Color(50, 55, 75)); }
        });

        buyBtn.addActionListener(ev -> {
            if (eco.getCapital() >= price) {
                eco.deductCapital(price);
                Vehicle bought = new Vehicle(-1, -1, null, cargo, cap, spd, maint);
                vm.addUnassignedVehiclee(bought);
                JOptionPane.showMessageDialog(this,
                    "Purchased! Assign it to a route by clicking a stop.",
                    "Dealership", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                errLbl.setText("Not enough capital!");
            }
        });

        textArea.add(nameLbl);
        textArea.add(Box.createVerticalStrut(3));
        textArea.add(statsLbl);
        textArea.add(Box.createVerticalStrut(3));
        textArea.add(priceLbl);
        textArea.add(errLbl);

        card.add(iconPnl, BorderLayout.NORTH);
        card.add(textArea, BorderLayout.CENTER);
        card.add(buyBtn, BorderLayout.SOUTH);

        return card;
    }
}
