package nukani.model.map;

import java.util.ArrayList;
import java.util.List;

public class Stop {
    private int x;
    private int y;
    private String name;

    @Override
    public String toString() { 
        return name + " (" + x + "," + y + ")"; 
    }

    public Stop(int x, int y, String name) {
        this.x = x;
        this.y = y;
        this.name = name;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public String getName() { return name; }
}