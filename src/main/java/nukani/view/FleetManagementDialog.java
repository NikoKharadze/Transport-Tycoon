package nukani.view;

import nukani.model.economy.EconomyManager;
import nukani.model.simulation.Vehicle;
import nukani.model.simulation.VehicleManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class FleetManagementDialog extends JDialog {

    private VehicleManager vmRef;
    private EconomyManager ecoRef;
    private Runnable onUpdateRef;

    private DefaultListModel<String> listModell;
    private JList<String> vehicleListt;
    private JButton unassignBtnn;
    private JButton sellBtnn;

    public FleetManagementDialog(JFrame parentt, VehicleManager vm, EconomyManager eco, Runnable onUpdate) {
        super(parentt, "FLEET MANAGEMENT", true);
        this.vmRef = vm;
        this.ecoRef = eco;
        this.onUpdateRef = onUpdate;

        setSize(600, 450);
        setLocationRelativeTo(parentt);
        setResizable(false);

        JPanel mainPnll = new JPanel(new BorderLayout(0, 10));
        mainPnll.setBackground(new Color(15, 15, 30));
        mainPnll.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titLbl = new JLabel("YOUR FLEET");
        titLbl.setForeground(Color.WHITE);
        titLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        titLbl.setHorizontalAlignment(SwingConstants.CENTER);

        listModell = new DefaultListModel<>();
        vehicleListt = new JList<>(listModell);
        vehicleListt.setBackground(new Color(25, 25, 50));
        vehicleListt.setForeground(Color.WHITE);
        vehicleListt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        vehicleListt.setSelectionBackground(new Color(50, 80, 140));
        vehicleListt.setSelectionForeground(Color.WHITE);
        vehicleListt.setCellRenderer(new FleetCellRendderr());

        JScrollPane scrollPnll = new JScrollPane(vehicleListt);
        scrollPnll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70)));
        scrollPnll.getViewport().setBackground(new Color(25, 25, 50));

        unassignBtnn = new JButton("UNASSIGN VEHICLE");
        sellBtnn = new JButton("SELL VEHICLE");

        styleDlgButtonn(unassignBtnn, new Color(60, 90, 160));
        styleDlgButtonn(sellBtnn, new Color(140, 40, 40));

        unassignBtnn.setEnabled(false);
        sellBtnn.setEnabled(false);

        vehicleListt.addListSelectionListener(e -> {
            boolean hasSel = vehicleListt.getSelectedIndex() >= 0;
            unassignBtnn.setEnabled(hasSel);
            sellBtnn.setEnabled(hasSel);
        });

        unassignBtnn.addActionListener(e -> doUnassignn());
        sellBtnn.addActionListener(e -> doSelll());

        JPanel botPnll = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        botPnll.setBackground(new Color(15, 15, 30));
        botPnll.add(unassignBtnn);
        botPnll.add(sellBtnn);

        mainPnll.add(titLbl, BorderLayout.NORTH);
        mainPnll.add(scrollPnll, BorderLayout.CENTER);
        mainPnll.add(botPnll, BorderLayout.SOUTH);

        setContentPane(mainPnll);
        refreshListt();
    }

    private void refreshListt() {
        listModell.clear();
        List<Vehicle> allVehicless = vmRef.getVehicles();
        for (Vehicle vv : allVehicless) {
            String entryy = vv.getVehicleIdd() + " | " + vv.getCargoType().getName()
                + " | Load: " + vv.getCurrentLoad() + "/" + vv.getCapacity()
                + " | Route: " + vv.getRouteDisplayy();
            listModell.addElement(entryy);
        }
        unassignBtnn.setEnabled(false);
        sellBtnn.setEnabled(false);
    }

    private Vehicle getSelectedVehiclee() {
        int idxx = vehicleListt.getSelectedIndex();
        if (idxx < 0) return null;
        List<Vehicle> allVehicless = vmRef.getVehicles();
        if (idxx >= allVehicless.size()) return null;
        return allVehicless.get(idxx);
    }

    private void doUnassignn() {
        Vehicle selVv = getSelectedVehiclee();
        if (selVv == null) return;
        vmRef.unassignVehiclee(selVv);
        refreshListt();
        if (onUpdateRef != null) onUpdateRef.run();
        JOptionPane.showMessageDialog(this,
            "Vehicle unassigned! You can reassign it from a stop.",
            "Unassigned", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doSelll() {
        Vehicle selVv = getSelectedVehiclee();
        if (selVv == null) return;
        int sellAmountt = selVv.getSellPricee();
        vmRef.sellVehiclee(selVv);
        ecoRef.processTransaction(sellAmountt);
        refreshListt();
        if (onUpdateRef != null) onUpdateRef.run();
        JOptionPane.showMessageDialog(this,
            "Vehicle sold for $" + sellAmountt + "!",
            "Sold", JOptionPane.INFORMATION_MESSAGE);
    }

    private void styleDlgButtonn(JButton btnn, Color bgCol) {
        btnn.setBackground(bgCol);
        btnn.setForeground(Color.WHITE);
        btnn.setFocusPainted(false);
        btnn.setOpaque(true);
        btnn.setBorderPainted(false);
        btnn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnn.setPreferredSize(new Dimension(200, 36));
    }

    private static class FleetCellRendderr extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> listt, Object valuee,
                int indexx, boolean isSelectedd, boolean cellHasFocuss) {
            JLabel lbll = (JLabel) super.getListCellRendererComponent(listt, valuee, indexx, isSelectedd, cellHasFocuss);
            lbll.setBorder(new EmptyBorder(6, 10, 6, 10));
            if (isSelectedd) {
                lbll.setBackground(new Color(50, 80, 140));
            } else {
                lbll.setBackground(indexx % 2 == 0 ? new Color(25, 25, 50) : new Color(30, 30, 58));
            }
            lbll.setForeground(Color.WHITE);
            lbll.setFont(new Font("Monospaced", Font.PLAIN, 13));
            return lbll;
        }
    }
}
