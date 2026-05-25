package nukani.model.simulation;

import java.awt.Color;
import java.util.Random;

public class Weather {
    private String currentWeatherr;
    private int weatherTickCounterr;
    private Random rng;

    public Weather() {
        currentWeatherr = "SUNNY";
        weatherTickCounterr = 0;
        rng = new Random();
    }

    public void tick() {
        weatherTickCounterr++;
        if (weatherTickCounterr % 30 == 0) {
            int roll = rng.nextInt(10);
            if (roll < 7) currentWeatherr = "SUNNY";
            else if (roll < 9) currentWeatherr = "RAINY";
            else currentWeatherr = "STORMY";
        }
    }

    public String getCurrentWeatherr() { return currentWeatherr; }

    public float getSpeedMultiplierr() {
        if (currentWeatherr.equals("SUNNY")) return 1.0f;
        if (currentWeatherr.equals("RAINY")) return 0.7f;
        return 0.4f;
    }

    public Color getWeatherColorr() {
        if (currentWeatherr.equals("SUNNY")) return new Color(255, 220, 50);
        if (currentWeatherr.equals("RAINY")) return new Color(80, 140, 220);
        return new Color(180, 60, 60);
    }
}
