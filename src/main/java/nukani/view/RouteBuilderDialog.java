package nukani.view;

import nukani.model.economy.EconomyManager;
import nukani.model.economy.Good;
import nukani.model.map.Route;
import nukani.model.map.Stop;
import nukani.model.simulation.Vehicle;
import nukani.model.simulation.VehicleManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RouteBuilderDialog extends JDialog {
    private Vehicle createdVehiclee;
    private DefaultListModel<Stop> rightModelTemp;
    private JList<Stop> leftListTmp;
    private JButton assignBtn;
    private VehicleManager vm;
    private EconomyManager eco;
    private Stop startStopRef;

    public RouteBuilderDialog(JFrame parent, Stop startStop,
                               List<Stop> allStops, VehicleManager vm, EconomyManager eco) {
        super(parent, "Route Builder", true);
        this.vm = vm;
        this.eco = eco;
        this.startStopRef = startStop;
        this.createdVehiclee = null;
        setSize(500, 400);
        setLocationRelativeTo(parent);

        JPanel mainPnl = new JPanel(new BorderLayout(6, 6));
        mainPnl.setBackground(new Color(15, 15, 30));
        mainPnl.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        DefaultListModel<Stop> leftModelTemp = new DefaultListModel<>();
        for (Stop s : allStops) {
            if (s != startStop) leftModelTemp.addElement(s);
        }
        leftListTmp = new JList<>(leftModelTemp);
        leftListTmp.setBackground(new Color(25, 25, 45));
        leftListTmp.setForeground(Color.WHITE);
        leftListTmp.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel leftPnl = new JPanel(new BorderLayout(0, 4));
        leftPnl.setBackground(new Color(15, 15, 30));
        JLabel leftTitle = new JLabel("Available Stops");
        leftTitle.setForeground(Color.WHITE);
        leftTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane leftScroll = new JScrollPane(leftListTmp);
        leftScroll.getViewport().setBackground(new Color(25, 25, 45));
        leftPnl.add(leftTitle, BorderLayout.NORTH);
        leftPnl.add(leftScroll, BorderLayout.CENTER);

        rightModelTemp = new DefaultListModel<>();
        rightModelTemp.addElement(startStop);
        JList<Stop> rightListTmp = new JList<>(rightModelTemp);
        rightListTmp.setBackground(new Color(25, 25, 45));
        rightListTmp.setForeground(Color.WHITE);
        rightListTmp.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel rightPnl = new JPanel(new BorderLayout(0, 4));
        rightPnl.setBackground(new Color(15, 15, 30));
        JLabel rightTitle = new JLabel("Route (loops back to start)");
        rightTitle.setForeground(Color.WHITE);
        rightTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        JScrollPane rightScroll = new JScrollPane(rightListTmp);
        rightScroll.getViewport().setBackground(new Color(25, 25, 45));
        rightPnl.add(rightTitle, BorderLayout.NORTH);
        rightPnl.add(rightScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPnl, rightPnl);
        splitPane.setDividerLocation(240);
        splitPane.setBackground(new Color(15, 15, 30));
        splitPane.setBorder(null);
        mainPnl.add(splitPane, BorderLayout.CENTER);

        JPanel btnPnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        btnPnl.setBackground(new Color(15, 15, 30));

        JButton addBtn = makeDialogBtn("Add Selected ->");
        JButton removeBtn = makeDialogBtn("Remove Last");
        assignBtn = makeDialogBtn("Assign Vehicle & Create");
        assignBtn.setEnabled(false);
        JButton cancelBtn = makeDialogBtn("Cancel");

        addBtn.addActionListener(e -> {
            Stop sel = leftListTmp.getSelectedValue();
            if (sel != null) {
                rightModelTemp.addElement(sel);
                assignBtn.setEnabled(rightModelTemp.size() >= 2);
            }
        });

        removeBtn.addActionListener(e -> {
            if (rightModelTemp.size() > 1) {
                rightModelTemp.removeElementAt(rightModelTemp.size() - 1);
                assignBtn.setEnabled(rightModelTemp.size() >= 2);
            }
        });

        assignBtn.addActionListener(e -> handleAssign(parent));
        cancelBtn.addActionListener(e -> dispose());

        btnPnl.add(addBtn);
        btnPnl.add(removeBtn);
        btnPnl.add(assignBtn);
        btnPnl.add(cancelBtn);
        mainPnl.add(btnPnl, BorderLayout.SOUTH);

        setContentPane(mainPnl);
    }

    private void handleAssign(JFrame parent) {
        Route routeTemp = new Route();
        for (int i2 = 0; i2 < rightModelTemp.size(); i2++) {
            routeTemp.addStop(rightModelTemp.getElementAt(i2));
        }

        List<Vehicle> unassigned = vm.getUnassignedVehicless();
        if (!unassigned.isEmpty()) {
            String[] opts = new String[unassigned.size()];
            for (int i2 = 0; i2 < unassigned.size(); i2++) {
                Vehicle uv = unassigned.get(i2);
                opts[i2] = uv.getVehicleIdd() + " (" + uv.getCargoType().getName() + ")";
            }
            String pickedStr = (String) JOptionPane.showInputDialog(this,
                "Select vehicle:", "Assign Vehicle",
                JOptionPane.QUESTION_MESSAGE, null, opts, opts[0]);
            if (pickedStr != null) {
                int idx2 = 0;
                for (int i2 = 0; i2 < opts.length; i2++) {
                    if (opts[i2].equals(pickedStr)) { idx2 = i2; break; }
                }
                Vehicle chosenV = unassigned.get(idx2);
                chosenV.assignRoute(routeTemp, startStopRef.getX(), startStopRef.getY());
                unassigned.remove(idx2);
                vm.addVehicle(chosenV);
                createdVehiclee = chosenV;
                dispose();
            }
        } else {
            String[] vehicleOptions = {
                "Coal Truck ($800 | Cap: 10 | Spd: 2)",
                "Heavy Coal Hauler ($2000 | Cap: 30 | Spd: 4)",
                "Timber Truck ($900 | Cap: 10 | Spd: 2)",
                "Iron Freighter ($1200 | Cap: 15 | Spd: 3)",
                "Steel Hauler ($2200 | Cap: 20 | Spd: 3)",
                "City Bus ($1500 | Cap: 20 | Spd: 2)",
                "Express Coach ($3000 | Cap: 40 | Spd: 1)"
            };
            String chosenVehicle = (String) JOptionPane.showInputDialog(this,
                "Select Vehicle to Purchase:", "Dealership",
                JOptionPane.QUESTION_MESSAGE, null, vehicleOptions, vehicleOptions[0]);
            if (chosenVehicle != null) {
                int costTemp = 0; int capTemp = 0; int spdTemp = 2; double maintTemp = 0.5;
                Good cargoTemp = null;
                if (chosenVehicle.startsWith("Coal Truck")) { cargoTemp = Good.coal(); costTemp = 800; capTemp = 10; spdTemp = 2; maintTemp = 0.8; }
                else if (chosenVehicle.startsWith("Heavy Coal")) { cargoTemp = Good.coal(); costTemp = 2000; capTemp = 30; spdTemp = 4; maintTemp = 2.0; }
                else if (chosenVehicle.startsWith("Timber")) { cargoTemp = Good.timber(); costTemp = 900; capTemp = 10; spdTemp = 2; maintTemp = 0.9; }
                else if (chosenVehicle.startsWith("Iron")) { cargoTemp = Good.iron(); costTemp = 1200; capTemp = 15; spdTemp = 3; maintTemp = 1.2; }
                else if (chosenVehicle.startsWith("Steel")) { cargoTemp = Good.steel(); costTemp = 2200; capTemp = 20; spdTemp = 3; maintTemp = 2.2; }
                else if (chosenVehicle.startsWith("City Bus")) { cargoTemp = Good.passengers(); costTemp = 1500; capTemp = 20; spdTemp = 2; maintTemp = 1.5; }
                else if (chosenVehicle.startsWith("Express")) { cargoTemp = Good.passengers(); costTemp = 3000; capTemp = 40; spdTemp = 1; maintTemp = 3.0; }

                if (cargoTemp != null && eco.getCapital() >= costTemp) {
                    eco.deductCapital(costTemp);
                    Vehicle newV = new Vehicle(startStopRef.getX(), startStopRef.getY(), routeTemp, cargoTemp, capTemp, spdTemp, maintTemp);
                    vm.addVehicle(newV);
                    createdVehiclee = newV;
                    dispose();
                } else if (cargoTemp != null) {
                    JOptionPane.showMessageDialog(this, "Not enough capital! You need $" + costTemp);
                }
            }
        }
    }

    private JButton makeDialogBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(50, 55, 75));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public Vehicle getCreatedVehiclee() { return createdVehiclee; }
}
