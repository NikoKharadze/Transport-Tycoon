package nukani.view;

import nukani.model.map.Map;
import nukani.model.map.Tile;
import nukani.model.simulation.Vehicle;
import nukani.model.simulation.VehicleManager;
import javax.swing.*;
import java.awt.*;

public class MinimapPanel extends JPanel {
    private Map mapData;
    private VehicleManager vmRef; 

    public MinimapPanel(Map m) {
        this.mapData = m;
        setBackground(new Color(15, 15, 30));
    }

    public void setVehicleManager(VehicleManager vm) {
        this.vmRef = vm;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (mapData == null) return;
        Graphics2D g2 = (Graphics2D) g;

        float cw = (float) getWidth() / mapData.width;
        float ch = (float) getHeight() / mapData.height;

        for (int x = 0; x < mapData.width; x++) {
            for (int y = 0; y < mapData.height; y++) {
                Tile t = mapData.getTile(x, y);
                Color c = new Color(35, 35, 50);
                
                if (t.getType().equals(Tile.ROAD)) c = new Color(130, 130, 140);
                else if (t.getType().equals(Tile.CITY)) c = new Color(70, 130, 200);
                else if (t.getType().equals(Tile.FACILITY)) c = new Color(200, 150, 50);
                
                if (mapData.getStopAt(x, y) != null) c = Color.WHITE;

                g2.setColor(c);
                g2.fillRect((int)(x * cw), (int)(y * ch), (int)Math.ceil(cw), (int)Math.ceil(ch));
            }
        }

        if (vmRef != null) {
            g2.setColor(Color.YELLOW);
            for (Vehicle v : vmRef.getVehicles()) {
                g2.fillRect((int)(v.getX() * cw), (int)(v.getY() * ch), Math.max(2, (int)cw), Math.max(2, (int)ch));
            }
        }
    }
}