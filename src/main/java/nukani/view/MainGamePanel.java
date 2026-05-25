package nukani.view;

import nukani.controller.GameController;
import nukani.model.economy.EconomyManager;
import nukani.model.map.*;
import nukani.model.simulation.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

public class MainGamePanel extends JPanel {
    private JLabel lblCap, lblGoods;
    private JLabel lblTick, lblSpeed;
    private JLabel lblWeatherr;
    private JTextArea demandAreaa;
    private EconomyManager eco;
    private RoadManager roadMgr;
    private SimulationEngine eng;
    private VehicleManager vehicleMgr;
    private Map gameMap;
    private MinimapPanel minimap;
    private String currentTool = "INTERACT";
    private JButton roadBtn, stopBtn, interactBtn, delBtn;
    private Runnable onMenuOpen;
    private boolean gameOverAlreadyShownFlag = false;
    private int tickCounterr = 0;
    private TileGridPanel gridPanel;
    private JButton activeToolBtn = null;
    private GameController controller;

    private JButton loadUnloadBtnn;
    private JLabel vehicleIdLbll;
    private JLabel vehicleLocLbll;
    private JLabel vehicleActionLbll;
    private JList<String> waitingVehicleListt;
    private DefaultListModel<String> waitingListModell;
    private HashMap<String, Vehicle> waitingVehicleMapp;
    private Vehicle selectedWaitingVehiclee = null;

    public MainGamePanel(Map m, EconomyManager eco, SimulationEngine eng, RoadManager rm, VehicleManager vm, GameController controller) {
        this.gameMap = m; this.eco = eco; this.eng = eng; this.roadMgr = rm; this.vehicleMgr = vm;
        this.controller = controller;
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        top.setBackground(new Color(22, 22, 42));
        lblCap = new JLabel("$" + (int)eco.getCapital());
        lblCap.setForeground(new Color(100, 200, 100));
        lblCap.setFont(new Font("Monospaced", Font.BOLD, 18));

        lblGoods = new JLabel("Stocks: Coal: 0 | Iron: 0 | Steel: 0 | Timber: 0");
        lblGoods.setForeground(new Color(180, 180, 200));
        lblGoods.setFont(new Font("SansSerif", Font.PLAIN, 14));

        lblTick = new JLabel("Tick: 0");
        lblTick.setForeground(new Color(160, 160, 200));
        lblTick.setFont(new Font("Monospaced", Font.PLAIN, 13));

        lblSpeed = new JLabel("Speed: PAUSE");
        lblSpeed.setForeground(new Color(200, 160, 80));
        lblSpeed.setFont(new Font("Monospaced", Font.PLAIN, 13));

        lblWeatherr = new JLabel("SUNNY");
        lblWeatherr.setForeground(new Color(255, 220, 50));
        lblWeatherr.setFont(new Font("Monospaced", Font.BOLD, 14));

        top.add(lblCap);
        top.add(lblGoods);
        top.add(lblTick);
        top.add(lblSpeed);
        top.add(lblWeatherr);

        gridPanel = new TileGridPanel();
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setPreferredSize(new Dimension(0, 220));
        bot.setBackground(new Color(26, 26, 46));
        bot.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(40, 40, 60)));

        minimap = new MinimapPanel(m);
        minimap.setVehicleManager(vehicleMgr);
        minimap.setPreferredSize(new Dimension(200, 200));

        JPanel mmWrap = new JPanel(new BorderLayout());
        mmWrap.setOpaque(false);
        mmWrap.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mmWrap.add(minimap, BorderLayout.CENTER);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        tools.setOpaque(false);

        interactBtn = new JButton("Interact");
        roadBtn     = new JButton("Road");
        stopBtn     = new JButton("Stop");
        delBtn      = new JButton("Delete");
        JButton shopBtn   = new JButton("Shop");
        JButton fleetBtn  = new JButton("Fleet");
        JButton statsBtn  = new JButton("Stats");
        JButton pauseBtn  = new JButton("||");
        JButton x1Btn     = new JButton("1x");
        JButton x2Btn     = new JButton("2x");
        JButton x4Btn     = new JButton("4x");
        JButton menuBtn   = new JButton("Menu");

        JButton[] allButtonsTmp = {interactBtn, roadBtn, stopBtn, delBtn, shopBtn, fleetBtn, statsBtn, pauseBtn, x1Btn, x2Btn, x4Btn, menuBtn};
        for (JButton b : allButtonsTmp) styleButton(b);

        tools.add(interactBtn); tools.add(roadBtn); tools.add(stopBtn); tools.add(delBtn);
        tools.add(shopBtn); tools.add(fleetBtn); tools.add(statsBtn);
        tools.add(createDivider());
        tools.add(pauseBtn); tools.add(x1Btn); tools.add(x2Btn); tools.add(x4Btn);
        tools.add(createDivider());
        tools.add(menuBtn);

        interactBtn.addActionListener(e -> selectTool("INTERACT", interactBtn));
        roadBtn.addActionListener(e -> selectTool("ROAD", roadBtn));
        stopBtn.addActionListener(e -> selectTool("PLACE_STOP", stopBtn));
        delBtn.addActionListener(e -> selectTool("DELETE", delBtn));

        selectTool("INTERACT", interactBtn);

        shopBtn.addActionListener(e -> {
            JFrame pf = (JFrame) SwingUtilities.getWindowAncestor(MainGamePanel.this);
            new VehiclePurchaseDialog(pf, vehicleMgr, eco, gameMap).setVisible(true);
        });

        fleetBtn.addActionListener(e -> {
            JFrame pf = (JFrame) SwingUtilities.getWindowAncestor(MainGamePanel.this);
            new FleetManagementDialog(pf, vehicleMgr, eco, () -> {
                updateCapital(eco.getCapital());
                repaint();
            }).setVisible(true);
        });

        statsBtn.addActionListener(e -> {
            GameStats sRef = controller.getStatss();
            String pName = controller.getPlayerNamee() != null ? controller.getPlayerNamee() : "Player";
            String msgTmp = "Player: " + pName + "\n"
                + "Total Deliveries: " + sRef.getTotalDeliveriess() + "\n"
                + "Total Revenue Earned: $" + (int)sRef.getTotalRevenuee() + "\n"
                + "Roads Built: " + sRef.getTotalRoadsBuiltt() + "\n"
                + "Vehicles Bought: " + sRef.getTotalVehiclesBoughtt() + "\n"
                + "Highest Capital: $" + (int)sRef.getHighestCapitall() + "\n"
                + "Current Tick: " + tickCounterr;
            JOptionPane.showMessageDialog(MainGamePanel.this, msgTmp, "Game Stats", JOptionPane.INFORMATION_MESSAGE);
        });

        pauseBtn.addActionListener(e -> { eng.setSpeed(SimulationEngine.PAUSE); lblSpeed.setText("Speed: PAUSE"); });
        x1Btn.addActionListener(e -> { eng.setSpeed(SimulationEngine.NORMAL); lblSpeed.setText("Speed: NORMAL"); });
        x2Btn.addActionListener(e -> { eng.setSpeed(SimulationEngine.FAST); lblSpeed.setText("Speed: FAST"); });
        x4Btn.addActionListener(e -> { eng.setSpeed(SimulationEngine.VERY_FAST); lblSpeed.setText("Speed: VERY_FAST"); });
        menuBtn.addActionListener(e -> { if (onMenuOpen != null) onMenuOpen.run(); });

        JPanel demandPnl = new JPanel(new BorderLayout(0, 2));
        demandPnl.setBackground(new Color(20, 20, 40));
        demandPnl.setBorder(BorderFactory.createEmptyBorder(6, 6, 4, 6));

        JLabel demandTitle = new JLabel("CITY DEMANDS");
        demandTitle.setForeground(Color.WHITE);
        demandTitle.setFont(new Font("SansSerif", Font.BOLD, 11));

        demandAreaa = new JTextArea("Loading...");
        demandAreaa.setEditable(false);
        demandAreaa.setBackground(new Color(20, 20, 40));
        demandAreaa.setForeground(Color.WHITE);
        demandAreaa.setFont(new Font("Monospaced", Font.PLAIN, 9));
        demandAreaa.setBorder(null);

        JScrollPane demandScroll = new JScrollPane(demandAreaa);
        demandScroll.setBorder(null);
        demandScroll.getViewport().setBackground(new Color(20, 20, 40));
        demandPnl.add(demandTitle, BorderLayout.NORTH);
        demandPnl.add(demandScroll, BorderLayout.CENTER);

        JPanel vehicleActionsPnl = new JPanel(new BorderLayout(0, 2));
        vehicleActionsPnl.setBackground(new Color(25, 25, 50));
        vehicleActionsPnl.setBorder(BorderFactory.createEmptyBorder(4, 6, 6, 6));

        JLabel vaTitleLbl = new JLabel("VEHICLE ACTIONS");
        vaTitleLbl.setForeground(Color.WHITE);
        vaTitleLbl.setFont(new Font("SansSerif", Font.BOLD, 10));

        waitingListModell = new DefaultListModel<>();
        waitingVehicleMapp = new HashMap<>();
        waitingVehicleListt = new JList<>(waitingListModell);
        waitingVehicleListt.setBackground(new Color(20, 20, 45));
        waitingVehicleListt.setForeground(Color.WHITE);
        waitingVehicleListt.setFont(new Font("Monospaced", Font.PLAIN, 9));
        waitingVehicleListt.setVisibleRowCount(2);
        JScrollPane waitingScrollTmp = new JScrollPane(waitingVehicleListt);
        waitingScrollTmp.setBorder(null);
        waitingScrollTmp.getViewport().setBackground(new Color(20, 20, 45));

        waitingVehicleListt.addListSelectionListener(selEvt -> {
            if (!selEvt.getValueIsAdjusting()) {
                String selKey = waitingVehicleListt.getSelectedValue();
                if (selKey != null && waitingVehicleMapp.containsKey(selKey)) {
                    selectedWaitingVehiclee = waitingVehicleMapp.get(selKey);
                    updateVehicleActionLabelss();
                }
            }
        });

        vehicleIdLbll = new JLabel("No vehicles waiting");
        vehicleIdLbll.setForeground(Color.GRAY);
        vehicleIdLbll.setFont(new Font("SansSerif", Font.BOLD, 10));

        vehicleLocLbll = new JLabel(" ");
        vehicleLocLbll.setForeground(new Color(255, 220, 60));
        vehicleLocLbll.setFont(new Font("SansSerif", Font.PLAIN, 9));

        vehicleActionLbll = new JLabel(" ");
        vehicleActionLbll.setForeground(new Color(80, 220, 80));
        vehicleActionLbll.setFont(new Font("SansSerif", Font.BOLD, 9));

        loadUnloadBtnn = new JButton("LOAD CARGO");
        loadUnloadBtnn.setBackground(new Color(40, 130, 40));
        loadUnloadBtnn.setForeground(Color.WHITE);
        loadUnloadBtnn.setFocusPainted(false);
        loadUnloadBtnn.setOpaque(true);
        loadUnloadBtnn.setBorderPainted(false);
        loadUnloadBtnn.setFont(new Font("SansSerif", Font.BOLD, 12));
        loadUnloadBtnn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loadUnloadBtnn.setVisible(false);

        loadUnloadBtnn.addActionListener(e -> {
            if (selectedWaitingVehiclee == null) return;
            if (selectedWaitingVehiclee.getWaitingActionn().equals("LOAD")) {
                selectedWaitingVehiclee.executeLoadd(gameMap, eco);
            } else {
                selectedWaitingVehiclee.executeUnloadd(gameMap, eco);
            }
            updateCapital(eco.getCapital());
            repaint();
        });

        JPanel statusPnlTmp = new JPanel();
        statusPnlTmp.setLayout(new BoxLayout(statusPnlTmp, BoxLayout.Y_AXIS));
        statusPnlTmp.setOpaque(false);
        statusPnlTmp.add(vehicleIdLbll);
        statusPnlTmp.add(vehicleLocLbll);
        statusPnlTmp.add(vehicleActionLbll);

        JPanel vaTopPnlTmp = new JPanel(new BorderLayout(0, 2));
        vaTopPnlTmp.setOpaque(false);
        vaTopPnlTmp.add(vaTitleLbl, BorderLayout.NORTH);
        vaTopPnlTmp.add(waitingScrollTmp, BorderLayout.CENTER);

        vehicleActionsPnl.add(vaTopPnlTmp, BorderLayout.NORTH);
        vehicleActionsPnl.add(statusPnlTmp, BorderLayout.CENTER);
        vehicleActionsPnl.add(loadUnloadBtnn, BorderLayout.SOUTH);

        JPanel rightWrapperPnl = new JPanel(new GridLayout(2, 1));
        rightWrapperPnl.setPreferredSize(new Dimension(180, 0));
        rightWrapperPnl.add(demandPnl);
        rightWrapperPnl.add(vehicleActionsPnl);

        bot.add(mmWrap, BorderLayout.WEST);
        bot.add(tools, BorderLayout.CENTER);
        bot.add(rightWrapperPnl, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bot, BorderLayout.SOUTH);
    }

    private void selectTool(String tool, JButton btn) {
        currentTool = tool;
        if (activeToolBtn != null) activeToolBtn.setBackground(new Color(50, 55, 75));
        activeToolBtn = btn;
        activeToolBtn.setBackground(new Color(40, 120, 40));
    }

    private void styleButton(JButton btn) {
        btn.setBackground(new Color(50, 55, 75));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != activeToolBtn) btn.setBackground(new Color(70, 75, 100));
            }
            public void mouseExited(MouseEvent e) {
                if (btn == activeToolBtn) btn.setBackground(new Color(40, 120, 40));
                else btn.setBackground(new Color(50, 55, 75));
            }
        });
    }

    private JLabel createDivider() {
        JLabel sep = new JLabel("  |  ");
        sep.setForeground(new Color(80, 80, 110));
        sep.setFont(new Font("SansSerif", Font.BOLD, 16));
        return sep;
    }

    public void setOnMenuOpen(Runnable r) { this.onMenuOpen = r; }

    public void updateCapital(double cap) {
        tickCounterr++;
        lblCap.setText("$" + (int)cap);
        lblTick.setText("Tick: " + tickCounterr);
        lblSpeed.setText("Speed: " + eng.getSpeedMode());

        Weather wRef = controller.getWeatherr();
        if (wRef != null) {
            lblWeatherr.setText(wRef.getCurrentWeatherr());
            lblWeatherr.setForeground(wRef.getWeatherColorr());
        }

        double c = 0, i2 = 0, s = 0, t = 0;
        for (Facility f : gameMap.getFacilities()) {
            String p = f.getProduces().getName();
            if (p.equals("Coal")) c += f.getCurrentStock();
            else if (p.equals("Iron")) i2 += f.getCurrentStock();
            else if (p.equals("Steel")) s += f.getCurrentStock();
            else if (p.equals("Timber")) t += f.getCurrentStock();
        }
        lblGoods.setText(String.format("Coal: %d | Iron: %d | Steel: %d | Timber: %d", (int)c, (int)i2, (int)s, (int)t));

        StringBuilder demandSb = new StringBuilder();
        for (City cityRef : gameMap.getCities()) {
            String topGood = cityRef.getMostUrgentDemandd();
            if (topGood != null) {
                demandSb.append(cityRef.getName()).append(": ")
                    .append(topGood).append(" (")
                    .append((int)cityRef.getDemandForr(topGood)).append(")\n");
            }
        }
        demandAreaa.setText(demandSb.toString());

        waitingListModell.clear();
        waitingVehicleMapp.clear();
        for (Vehicle vRef : vehicleMgr.getVehicles()) {
            if (vRef.isWaitingForPlayerr() && vRef.getCurrentWaitingStoop() != null) {
                String keyTmp = vRef.getVehicleIdd() + " - " + vRef.getCargoType().getName();
                waitingListModell.addElement(keyTmp);
                waitingVehicleMapp.put(keyTmp, vRef);
            }
        }

        if (waitingListModell.isEmpty()) {
            selectedWaitingVehiclee = null;
            vehicleIdLbll.setText("No vehicles waiting");
            vehicleIdLbll.setForeground(Color.GRAY);
            vehicleLocLbll.setText(" ");
            vehicleActionLbll.setText(" ");
            loadUnloadBtnn.setVisible(false);
        } else {
            if (selectedWaitingVehiclee == null
                    || !vehicleMgr.getVehicles().contains(selectedWaitingVehiclee)
                    || !selectedWaitingVehiclee.isWaitingForPlayerr()) {
                selectedWaitingVehiclee = waitingVehicleMapp.get(waitingListModell.getElementAt(0));
                waitingVehicleListt.setSelectedIndex(0);
            }
            updateVehicleActionLabelss();
        }

        if (eco.checkBankruptcy()) {
            lblCap.setForeground(new Color(220, 60, 60));
            if (!gameOverAlreadyShownFlag) {
                gameOverAlreadyShownFlag = true;
                eng.pause();
                JOptionPane.showMessageDialog(this, "BANKRUPT! Game Over.");
            }
        } else {
            lblCap.setForeground(eco.isNearBankruptcy() ? new Color(220, 80, 80) : new Color(100, 200, 100));
        }
        minimap.repaint();
    }

    private void updateVehicleActionLabelss() {
        if (selectedWaitingVehiclee == null) return;
        String cargoNameTmp = selectedWaitingVehiclee.getCargoType().getName();
        String vTypeTmp = cargoNameTmp.equals("Passengers") ? "Bus" : "Truck";
        vehicleIdLbll.setText(selectedWaitingVehiclee.getVehicleIdd() + " - " + cargoNameTmp + " " + vTypeTmp);
        vehicleIdLbll.setForeground(Color.WHITE);
        String stopNameTmp2 = selectedWaitingVehiclee.getCurrentWaitingStoop() != null
            ? selectedWaitingVehiclee.getCurrentWaitingStoop().getName() : "Unknown";
        vehicleLocLbll.setText("At: " + stopNameTmp2);
        if (selectedWaitingVehiclee.getWaitingActionn().equals("LOAD")) {
            vehicleActionLbll.setText("Ready to LOAD " + cargoNameTmp.toLowerCase());
            vehicleActionLbll.setForeground(new Color(80, 220, 80));
            loadUnloadBtnn.setText("LOAD CARGO");
            loadUnloadBtnn.setBackground(new Color(40, 130, 40));
        } else {
            vehicleActionLbll.setText("Ready to DELIVER " + cargoNameTmp.toLowerCase());
            vehicleActionLbll.setForeground(new Color(255, 165, 0));
            loadUnloadBtnn.setText("DELIVER");
            loadUnloadBtnn.setBackground(new Color(180, 100, 20));
        }
        loadUnloadBtnn.setVisible(true);
    }

    private class TileGridPanel extends JPanel {
        private Point origin;
        private int pulseFramee = 0;
        private List<int[]> spawnEffectss = new ArrayList<>();
        private boolean isDraggingRoadd = false;
        
        private Image treeImg;

        public void triggerSpawnEffect(int tileX, int tileY) {
            spawnEffectss.add(new int[]{tileX, tileY, 0});
        }

        private boolean isRoadOrBuildingg(int x, int y) {
            if (!gameMap.isInBounds(x, y)) return false;
            String tTyp = gameMap.getTile(x, y).getType();
            return tTyp.equals(Tile.ROAD) || tTyp.equals(Tile.CITY) || tTyp.equals(Tile.FACILITY);
        }

        public TileGridPanel() {
            setPreferredSize(new Dimension(gameMap.width * 32, gameMap.height * 32));
            setBackground(new Color(18, 18, 35));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        handleRightClick(e);
                        return;
                    }
                    int tx = e.getX() / 32, ty = e.getY() / 32;
                    
                    if (currentTool.equals("ROAD")) {
                        isDraggingRoadd = true;
                        if (gameMap.isInBounds(tx, ty)) { 
                            if (!roadMgr.canPlaceRoad(tx, ty)) {
                                JOptionPane.showMessageDialog(MainGamePanel.this, 
                                    "Cannot place a road here!\n- Must connect to a road or building.\n- Terrain cannot be too steep.\n- Cannot form solid 2x2 blocks of roads.", 
                                    "Invalid Placement", 
                                    JOptionPane.WARNING_MESSAGE);
                            } else if (eco.getCapital() < 50) { 
                                JOptionPane.showMessageDialog(MainGamePanel.this, 
                                    "Not enough capital! Roads cost $50.", 
                                    "Out of Funds", 
                                    JOptionPane.ERROR_MESSAGE);
                            } else {
                                roadMgr.placeRoad(tx, ty, eco); 
                                repaint(); 
                            }
                        }
                    } else if (currentTool.equals("DELETE")) {
                        if (gameMap.isInBounds(tx, ty)) {
                            if (gameMap.getStopAt(tx, ty) != null) {
                                gameMap.removeStopAt(tx, ty);
                            } 
                            else if (gameMap.getTile(tx, ty).getType().equals(Tile.ROAD)) {
                                if (roadMgr.canRemoveRoad(tx, ty)) {
                                    roadMgr.removeRoad(tx, ty);
                                } else {
                                    JOptionPane.showMessageDialog(MainGamePanel.this, 
                                        "Cannot delete this road!\nIt would sever the connection and leave hanging roads.\nYou must demolish roads from the outside edges first.", 
                                        "Cannot Delete Road", 
                                        JOptionPane.WARNING_MESSAGE);
                                }
                            }
                            repaint();
                        }
                    } else if (currentTool.equals("INTERACT")) {
                        origin = new Point(e.getPoint());
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) { isDraggingRoadd = false; }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) return;
                    int tx = e.getX() / 32, ty = e.getY() / 32;
                    if (!gameMap.isInBounds(tx, ty)) return;

                    if (currentTool.equals("PLACE_STOP")) {
                        if (gameMap.getTile(tx, ty).getType().equals(Tile.ROAD)) {
                            String stopName = JOptionPane.showInputDialog(MainGamePanel.this,
                                "Enter a name for this stop:", "New Station", JOptionPane.PLAIN_MESSAGE);
                            if (stopName != null) {
                                if (stopName.trim().isEmpty()) stopName = "Station";
                                gameMap.addStop(new Stop(tx, ty, stopName.trim()));
                            }
                        } else {
                            JOptionPane.showMessageDialog(MainGamePanel.this, "Stops can only be placed on road tiles!");
                        }
                    } else if (currentTool.equals("INTERACT")) {
                        Stop clickedStop = gameMap.getStopAt(tx, ty);
                        if (clickedStop != null) {
                            eng.setSpeed(SimulationEngine.PAUSE);

                            List<Stop> allStopsTmp = gameMap.getStops();
                            List<Stop> otherStopsTmp = new ArrayList<>();
                            for (Stop sTmp : allStopsTmp) {
                                if (sTmp != clickedStop) otherStopsTmp.add(sTmp);
                            }
                            if (otherStopsTmp.isEmpty()) {
                                JOptionPane.showMessageDialog(MainGamePanel.this, "Place at least one more stop to create a route!");
                                eng.setSpeed(SimulationEngine.NORMAL);
                                repaint();
                                minimap.repaint();
                                return;
                            }

                            String[] stopNamesTmp = new String[otherStopsTmp.size()];
                            for (int i2 = 0; i2 < otherStopsTmp.size(); i2++) stopNamesTmp[i2] = otherStopsTmp.get(i2).getName();
                            JComboBox<String> destComboTmp = new JComboBox<>(stopNamesTmp);
                            Object[] msgPanelTmp = {"From: " + clickedStop.getName() + "\nGo to:", destComboTmp};
                            int resultTmp = JOptionPane.showConfirmDialog(MainGamePanel.this, msgPanelTmp, "Create Route", JOptionPane.OK_CANCEL_OPTION);

                            if (resultTmp == JOptionPane.OK_OPTION) {
                                Stop destStopTmp = otherStopsTmp.get(destComboTmp.getSelectedIndex());
                                Route routeTmp = new Route();
                                routeTmp.addStop(clickedStop);
                                routeTmp.addStop(destStopTmp);

                                List<Vehicle> unassignedTmp = vehicleMgr.getUnassignedVehicless();
                                Vehicle chosenVehicleTmp = null;

                                if (!unassignedTmp.isEmpty()) {
                                    String[] uvOptsTmp = new String[unassignedTmp.size()];
                                    for (int i2 = 0; i2 < unassignedTmp.size(); i2++) {
                                        uvOptsTmp[i2] = unassignedTmp.get(i2).getVehicleIdd() + " (" + unassignedTmp.get(i2).getCargoType().getName() + ")";
                                    }
                                    JComboBox<String> uvComboTmp = new JComboBox<>(uvOptsTmp);
                                    int uvResTmp = JOptionPane.showConfirmDialog(MainGamePanel.this,
                                        new Object[]{"Pick a vehicle:", uvComboTmp}, "Assign Vehicle", JOptionPane.OK_CANCEL_OPTION);
                                    if (uvResTmp == JOptionPane.OK_OPTION) {
                                        int uvIdxTmp = uvComboTmp.getSelectedIndex();
                                        chosenVehicleTmp = unassignedTmp.get(uvIdxTmp);
                                        chosenVehicleTmp.assignRoute(routeTmp, clickedStop.getX(), clickedStop.getY());
                                        unassignedTmp.remove(uvIdxTmp);
                                        vehicleMgr.addVehicle(chosenVehicleTmp);
                                    }
                                } else {
                                    String[] buyOptsTmp = {
                                        "Coal Truck ($800)", "Heavy Coal Hauler ($2000)",
                                        "Timber Truck ($900)", "Iron Freighter ($1200)",
                                        "Steel Hauler ($2200)", "City Bus ($1500)", "Express Coach ($3000)"
                                    };
                                    JComboBox<String> buyComboTmp = new JComboBox<>(buyOptsTmp);
                                    int buyResTmp = JOptionPane.showConfirmDialog(MainGamePanel.this,
                                        new Object[]{"Buy a vehicle:", buyComboTmp}, "Purchase Vehicle", JOptionPane.OK_CANCEL_OPTION);
                                    if (buyResTmp == JOptionPane.OK_OPTION) {
                                        String bPickedTmp = (String) buyComboTmp.getSelectedItem();
                                        int costTmp = 0; int capTmp = 0; int spdTmp = 2; double maintTmp = 0.5;
                                        nukani.model.economy.Good cargoTmp = null;
                                        if (bPickedTmp.startsWith("Coal Truck")) { cargoTmp = nukani.model.economy.Good.coal(); costTmp = 800; capTmp = 10; spdTmp = 2; maintTmp = 0.8; }
                                        else if (bPickedTmp.startsWith("Heavy Coal")) { cargoTmp = nukani.model.economy.Good.coal(); costTmp = 2000; capTmp = 30; spdTmp = 4; maintTmp = 2.0; }
                                        else if (bPickedTmp.startsWith("Timber")) { cargoTmp = nukani.model.economy.Good.timber(); costTmp = 900; capTmp = 10; spdTmp = 2; maintTmp = 0.9; }
                                        else if (bPickedTmp.startsWith("Iron")) { cargoTmp = nukani.model.economy.Good.iron(); costTmp = 1200; capTmp = 15; spdTmp = 3; maintTmp = 1.2; }
                                        else if (bPickedTmp.startsWith("Steel")) { cargoTmp = nukani.model.economy.Good.steel(); costTmp = 2200; capTmp = 20; spdTmp = 3; maintTmp = 2.2; }
                                        else if (bPickedTmp.startsWith("City Bus")) { cargoTmp = nukani.model.economy.Good.passengers(); costTmp = 1500; capTmp = 20; spdTmp = 2; maintTmp = 1.5; }                                        else if (bPickedTmp.startsWith("Express")) { cargoTmp = nukani.model.economy.Good.passengers(); costTmp = 3000; capTmp = 40; spdTmp = 1; maintTmp = 3.0; }
                                        if (cargoTmp != null && eco.getCapital() >= costTmp) {
                                            eco.deductCapital(costTmp);
                                            Vehicle newVTmp = new Vehicle(clickedStop.getX(), clickedStop.getY(), routeTmp, cargoTmp, capTmp, spdTmp, maintTmp);
                                            vehicleMgr.addVehicle(newVTmp);
                                            chosenVehicleTmp = newVTmp;
                                        } else if (cargoTmp != null) {
                                            JOptionPane.showMessageDialog(MainGamePanel.this, "Not enough capital! Need $" + costTmp);
                                        }
                                    }
                                }
                                if (chosenVehicleTmp != null) triggerSpawnEffect(tx, ty);
                            }
                            eng.setSpeed(SimulationEngine.NORMAL);
                        }
                    }
                    repaint();
                    minimap.repaint();
                }
            });

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) return;
                    int tx = e.getX() / 32, ty = e.getY() / 32;
                    if (isDraggingRoadd && currentTool.equals("ROAD")) {
                        if (gameMap.isInBounds(tx, ty)) { 
                            if (roadMgr.canPlaceRoad(tx, ty) && eco.getCapital() >= 50) {
                                roadMgr.placeRoad(tx, ty, eco); 
                                repaint(); 
                            }
                        }
                    } else if (currentTool.equals("DELETE")) {
                        if (gameMap.isInBounds(tx, ty) && gameMap.getTile(tx, ty).getType().equals(Tile.ROAD)) { 
                            if (roadMgr.canRemoveRoad(tx, ty)) {
                                roadMgr.removeRoad(tx, ty); 
                                repaint(); 
                            }
                        }
                    } else if (currentTool.equals("INTERACT") && origin != null) {
                        JViewport viewPort = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, TileGridPanel.this);
                        if (viewPort != null) {
                            int deltaX = origin.x - e.getX();
                            int deltaY = origin.y - e.getY();
                            Rectangle view = viewPort.getViewRect();
                            view.x += deltaX; view.y += deltaY;
                            scrollRectToVisible(view);
                        }
                    }
                }
            });
        }

        private void handleRightClick(MouseEvent e) {
            int tx = e.getX()/32, ty = e.getY()/32;
            if (!gameMap.isInBounds(tx, ty)) return;
            Tile clickedTile = gameMap.getTile(tx, ty);
            StringBuilder infoText = new StringBuilder();
            infoText.append("Tile [").append(tx).append(", ").append(ty).append("]\n");
            infoText.append("Type: ").append(clickedTile.getType()).append("\n");
            infoText.append("Elevation: ").append(clickedTile.getElevation()).append("\n");
            City cityHere = gameMap.getCityAt(tx, ty);
            Facility facilityHere = gameMap.getFacilityAt(tx, ty);
            Stop stopHere = gameMap.getStopAt(tx, ty);
            if (cityHere != null) {
                infoText.append("\n-- CITY --\n");
                infoText.append("Name: ").append(cityHere.getName()).append("\n");
                infoText.append("Population: ").append(cityHere.getPopulationn()).append("\n");
            }
            if (facilityHere != null) {
                infoText.append("\n-- FACILITY --\n");
                infoText.append("Name: ").append(facilityHere.getName()).append("\n");
                infoText.append("Produces: ").append(facilityHere.getProduces().getName()).append("\n");
                infoText.append("Stock: ").append((int)facilityHere.getCurrentStock()).append("/100\n");
            }
            if (stopHere != null) {
                infoText.append("\n-- STOP --\n");
                infoText.append("Name: ").append(stopHere.getName()).append("\n");
            }
            if (clickedTile.getType().equals(Tile.ROAD)) {
                boolean checkFlag1 = false;
                for (Stop s : gameMap.getStops()) {
                    if (roadMgr.getGraph().isConnected(tx, ty, s.getX(), s.getY())) { checkFlag1 = true; break; }
                }
                infoText.append("\nConnected to stop: ").append(checkFlag1 ? "Yes" : "No").append("\n");
            }
            JOptionPane.showMessageDialog(TileGridPanel.this, infoText.toString(), "Tile Info", JOptionPane.PLAIN_MESSAGE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pulseFramee = (pulseFramee + 1) % 60;

            for (int x = 0; x < gameMap.width; x++) for (int y = 0; y < gameMap.height; y++) {
                Tile t = gameMap.getTile(x, y);
                String tType = t.getType();
                int elev = t.getElevation();

                if (tType.equals(Tile.ROAD)) {
                    g.setColor(new Color(80, 80, 85));
                    g.fillRect(x*32, y*32, 32, 32);
                    g.setColor(new Color(95, 95, 100));
                    g.fillRect(x*32+1, y*32+1, 30, 30);

                    boolean hasNorth = y > 0 && isRoadOrBuildingg(x, y-1);
                    boolean hasSouth = y < gameMap.height-1 && isRoadOrBuildingg(x, y+1);
                    boolean hasWest  = x > 0 && isRoadOrBuildingg(x-1, y);
                    boolean hasEast  = x < gameMap.width-1 && isRoadOrBuildingg(x+1, y);

                    g.setColor(new Color(200, 180, 50, 120));
                    if (hasNorth || hasSouth) {
                        for (int dy = 0; dy < 32; dy += 8) g.fillRect(x*32+15, y*32+dy, 2, 4);
                    }
                    if (hasWest || hasEast) {
                        for (int dx = 0; dx < 32; dx += 8) g.fillRect(x*32+dx, y*32+15, 4, 2);
                    }

                    g.setColor(new Color(60, 60, 65));
                    if (!hasNorth) g.fillRect(x*32, y*32, 32, 2);
                    if (!hasSouth) g.fillRect(x*32, y*32+30, 32, 2);
                    if (!hasWest)  g.fillRect(x*32, y*32, 2, 32);
                    if (!hasEast)  g.fillRect(x*32+30, y*32, 2, 32);

                    boolean vehicleOnTile = false;
                    for (Vehicle vChk : vehicleMgr.getVehicles()) {
                        if (vChk.getX() == x && vChk.getY() == y) { vehicleOnTile = true; break; }
                    }
                    if (vehicleOnTile) {
                        g.setColor(new Color(255, 255, 100, 30));
                        g.fillRect(x*32, y*32, 32, 32);
                    }

                } else if (tType.equals(Tile.CITY)) {
                    g.setColor(new Color(55, 105, 195));
                    g.fillRect(x*32, y*32, 32, 32);
                } else if (tType.equals(Tile.FACILITY)) {
                    Facility f = gameMap.getFacilityAt(x, y);
                    Color baseColor = Color.YELLOW;
                    boolean isForestry = false;
                    
                    if (f != null) {
                        String p = f.getProduces().getName();
                        if (p.equals("Coal")) baseColor = new Color(50, 50, 50);
                        else if (p.equals("Iron")) baseColor = new Color(139, 69, 19);
                        else if (p.equals("Steel")) baseColor = Color.LIGHT_GRAY;
                        else if (p.equals("Timber")) {
                            baseColor = new Color(34, 139, 34);
                            isForestry = true; 
                        }
                        else if (p.equals("Paper")) baseColor = new Color(210, 180, 50);
                        else if (p.equals("Passengers")) baseColor = new Color(180, 80, 180);
                    }
                    g.setColor(baseColor);
                    g.fillRect(x*32, y*32, 32, 32);
                    
                    if (isForestry && treeImg != null) {
                        g.drawImage(treeImg, x*32+2, y*32+2, 28, 28, null);
                    }
                    
                } else { 
                    Color baseColor;
                    if (elev == 0) baseColor = new Color(55, 100, 65);
                    else if (elev == 1) baseColor = new Color(40, 75, 55);
                    else if (elev == 2) baseColor = new Color(35, 65, 40);
                    else baseColor = new Color(20, 40, 25);
                    
                    g.setColor(baseColor);
                    g.fillRect(x*32, y*32, 32, 32);
                }

                g.setColor(new Color(20, 20, 40));
                g.drawRect(x*32, y*32, 32, 32);

                if (tType.equals(Tile.EMPTY)) {
                    if (elev >= 0) {
                        g.setFont(new Font("SansSerif", Font.PLAIN, 8));
                        g.setColor(new Color(120, 120, 150));
                        g.drawString(String.valueOf(elev), x*32 + 3, y*32 + 10);
                    }
                    if (x % 5 == 0 && y % 5 == 0) {
                        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
                        g.setColor(new Color(70, 70, 90));
                        g.drawString(x + "," + y, x*32 + 2, y*32 + 28);
                    }
                }

                if (tType.equals(Tile.CITY)) {
                    City cityHere = gameMap.getCityAt(x, y);
                    if (cityHere != null && x == cityHere.getStartXX() && y == cityHere.getStartYY()) {
                        g.setFont(new Font("SansSerif", Font.BOLD, 7));
                        g.setColor(Color.WHITE);
                        String cityLabel = cityHere.getName();
                        FontMetrics fm = g.getFontMetrics();
                        int labelW = fm.stringWidth(cityLabel);
                        int drawXX = x*32 + (64 - labelW) / 2;
                        g.drawString(cityLabel, drawXX, y*32 + 20);

                        String topDemand = cityHere.getMostUrgentDemandd();
                        if (topDemand != null) {
                            String bubbleText = topDemand.length() > 5 ? topDemand.substring(0, 5) : topDemand;
                            int bx = x*32;
                            int by = y*32 - 14;
                            if (by >= 0) {
                                g2.setColor(Color.WHITE);
                                g2.fillRoundRect(bx, by, 20, 14, 4, 4);
                                g2.setColor(new Color(100, 100, 120));
                                g2.drawRoundRect(bx, by, 20, 14, 4, 4);
                                g2.setColor(Color.BLACK);
                                g2.setFont(new Font("SansSerif", Font.PLAIN, 6));
                                g2.drawString(bubbleText, bx + 2, by + 10);
                            }
                        }
                    }
                }

                if (tType.equals(Tile.FACILITY)) {
                    Facility facHere = gameMap.getFacilityAt(x, y);
                    if (facHere != null && x == facHere.getX() && y == facHere.getY()) {
                        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
                        g.setColor(Color.YELLOW);
                        String facLabel = facHere.getName();
                        FontMetrics fm = g.getFontMetrics();
                        int labelW = fm.stringWidth(facLabel);
                        int drawXX = x*32 + (64 - labelW) / 2;
                        g.drawString(facLabel, drawXX, y*32 + 18);
                        double stockRatio = facHere.getCurrentStock() / 100.0;
                        int barW = (int)(28 * stockRatio);
                        g.setColor(new Color(30, 160, 30));
                        g.fillRect(x*32 + 2, y*32 + 27, barW, 4);
                        g.setColor(new Color(60, 60, 60));
                        g.drawRect(x*32 + 2, y*32 + 27, 28, 4);
                    }
                }

                Stop stopHereTmp = gameMap.getStopAt(x, y);
                if (stopHereTmp != null) {
                    boolean vWaitingHere = false;
                    for (Vehicle vChk2 : vehicleMgr.getVehicles()) {
                        if (vChk2.isWaitingForPlayerr() && vChk2.getX() == x && vChk2.getY() == y) {
                            vWaitingHere = true;
                            break;
                        }
                    }
                    if (vWaitingHere) {
                        float pulseTmp = 2 + (float)(Math.sin(pulseFramee * 0.15)) * 2;
                        g2.setColor(new Color(255, 140, 0, 150));
                        g2.fillOval(x*32 + (int)(6-pulseTmp), y*32 + (int)(2-pulseTmp),
                            (int)(20+pulseTmp*2), (int)(20+pulseTmp*2));
                    }

                    g.setColor(new Color(220, 220, 220));
                    g.fillRect(x*32+15, y*32+8, 3, 20);

                    g2.setColor(new Color(30, 100, 220));
                    g2.fillRoundRect(x*32+6, y*32+4, 20, 12, 4, 4);
                    g2.setColor(Color.WHITE);
                    g2.drawRoundRect(x*32+6, y*32+4, 20, 12, 4, 4);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 6));
                    g2.setColor(Color.WHITE);
                    g2.drawString("BUS", x*32+9, y*32+13);

                    String stopNameTmp = stopHereTmp.getName();
                    String stopDisplayTmp = stopNameTmp.length() > 7 ? stopNameTmp.substring(0, 7) : stopNameTmp;
                    g.setFont(new Font("SansSerif", Font.PLAIN, 6));
                    g.setColor(new Color(255, 255, 150));
                    g.drawString(stopDisplayTmp, x*32+2, y*32+31);
                }
            }

            for (Vehicle v : vehicleMgr.getVehicles()) {
                int drawXX = (int) v.getPixelXX();
                int drawYY = (int) v.getPixelYY();
                String cargoName = v.getCargoType().getName();
                
                Color vehicleColor;
                switch (cargoName) {
                    case "Coal":       vehicleColor = new Color(60, 60, 60);    break;
                    case "Iron":       vehicleColor = new Color(139, 90, 43);   break;
                    case "Steel":      vehicleColor = new Color(180, 180, 190); break;
                    case "Timber":     vehicleColor = new Color(34, 120, 34);   break;
                    case "Passengers": vehicleColor = new Color(30, 100, 220);  break;
                    default:           vehicleColor = new Color(220, 180, 0);   break;
                }
                g2.setColor(vehicleColor);
                g2.fillRoundRect(drawXX + 4, drawYY + 4, 24, 24, 8, 8);
                g2.setColor(vehicleColor.darker());
                g2.drawRoundRect(drawXX + 4, drawYY + 4, 24, 24, 8, 8);
                
                g2.setColor(Color.WHITE);
                g2.fillOval(drawXX + 5, drawYY + 22, 5, 5);
                g2.fillOval(drawXX + 22, drawYY + 22, 5, 5);
                

                if (v.getCurrentLoad() > 0) {
                    float loadPct = (float) v.getCurrentLoad() / v.getCapacity();
                    g2.setColor(new Color(50, 220, 50));
                    g2.fillRect(drawXX + 5, drawYY + 27, (int)(22 * loadPct), 3);
                }
                
                if (v.isWaitingForPlayerr()) {
                    g2.setColor(new Color(255, 200, 0));
                    g2.drawRoundRect(drawXX + 3, drawYY + 3, 26, 26, 8, 8);
                }
                
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 8));
                g2.drawString(v.getVehicleIdd(), drawXX + 7, drawYY + 18);
            }

            Iterator<int[]> spawnIt = spawnEffectss.iterator();
            while (spawnIt.hasNext()) {
                int[] eff = spawnIt.next();
                int tileX = eff[0], tileY = eff[1], frameCountt = eff[2];
                if (frameCountt < 20) {
                    float alphaa = 1.0f - (frameCountt / 20.0f);
                    float sizee = 32 + frameCountt * 2;
                    g2.setColor(new Color(100, 200, 255, (int)(alphaa * 200)));
                    g2.drawOval((int)(tileX*32 - (sizee-32)/2), (int)(tileY*32 - (sizee-32)/2), (int)sizee, (int)sizee);
                    eff[2]++;
                } else {
                    spawnIt.remove();
                }
            }

            String weatherStateTmp = controller.getWeatherr().getCurrentWeatherr();
            if (weatherStateTmp.equals("RAINY")) {
                g2.setColor(new Color(80, 120, 200, 25));
                g2.fillRect(0, 0, getWidth(), getHeight());
            } else if (weatherStateTmp.equals("STORMY")) {
                g2.setColor(new Color(150, 30, 30, 40));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}