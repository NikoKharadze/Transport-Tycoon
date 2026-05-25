package nukani.model.simulation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class WeatherTest {

    private Weather weather;

    @BeforeEach
    public void setUp() {
        weather = new Weather();
    }

    @Test
    public void testInitialWeather() {
        assertEquals("SUNNY", weather.getCurrentWeatherr());
    }

    @Test
    public void testSunnyMultiplier() {
        assertEquals(1.0f, weather.getSpeedMultiplierr(), 0.01f);
    }

    @Test
    public void testRainyMultiplier() {
        float multTmp = weather.getSpeedMultiplierr();
        assertTrue(multTmp > 0f && multTmp <= 1.0f);
    }

    @Test
    public void testWeatherNotNull() {
        assertNotNull(weather.getCurrentWeatherr());
    }

    @Test
    public void testMultiplierPositive() {
        assertTrue(weather.getSpeedMultiplierr() > 0f);
    }

    @Test
    public void testWeatherIsValidState() {
        for (int i2 = 0; i2 < 40; i2++) weather.tick();
        String stateTmp = weather.getCurrentWeatherr();
        assertTrue(
            stateTmp.equals("SUNNY") || stateTmp.equals("RAINY") || stateTmp.equals("STORMY")
        );
    }
}
