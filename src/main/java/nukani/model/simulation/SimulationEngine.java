package nukani.model.simulation;

import nukani.model.economy.EconomyManager;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

public class SimulationEngine {
    
    public static final String PAUSE = "PAUSE";
    public static final String NORMAL = "NORMAL";
    public static final String FAST = "FAST";
    public static final String VERY_FAST = "VERY_FAST";

    private int tickRate;
    private String speedMode;
    private boolean running;
    private EconomyManager economy;
    private Timer timer;
    private List<Runnable> tickListeners;

    public SimulationEngine(EconomyManager economy) {
        this.economy = economy;
        this.tickListeners = new ArrayList<>();
        this.running = false;
        this.speedMode = PAUSE;
        this.tickRate = 0;
        this.timer = new Timer(1000, e -> tick());
        this.timer.setRepeats(true);
    }

    public void setSpeed(String mode) {
        speedMode = mode;
        timer.stop();
        if (mode.equals(PAUSE)) {
            tickRate = 0;
            running = false;
            return;
        }
        if (mode.equals(NORMAL)) {
            tickRate = 1000;
        } else if (mode.equals(FAST)) {
            tickRate = 500;
        } else if (mode.equals(VERY_FAST)) {
            tickRate = 250;
        }
        timer.setDelay(tickRate);
        timer.setInitialDelay(tickRate);
        timer.start();
        running = true;
    }

    public void pause() {
        setSpeed(PAUSE);
    }

    public void tick() {
        economy.processTransaction(-2.0);
        for (Runnable listener : tickListeners) {
            listener.run();
        }
    }

    public void addTickListener(Runnable listener) {
        tickListeners.add(listener);
    }

    public void resetEconomy(EconomyManager newEconomy) {
        this.economy = newEconomy;
    }

    public String getSpeedMode() {
        return speedMode;
    }

    public boolean isRunning() {
        return running;
    }
}
