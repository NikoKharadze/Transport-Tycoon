package nukani.model.simulation;

import java.io.*;

public class SaveManager {

    public void saveGame(GameState state, String playerName) {
        String filePath = playerName + "_save.dat";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(state);
            System.out.println("[SaveManager] Game saved to " + filePath);
        } catch (IOException e) {
            System.err.println("[SaveManager] ERROR: could not save game -- " + e.getMessage());
            e.printStackTrace();
        }
    }

    public GameState loadGame(String playerName) {
        String filePath = playerName + "_save.dat";
        GameState resultTemp = null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            resultTemp = (GameState) ois.readObject();
            System.out.println("[SaveManager] Game loaded from " + filePath);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[SaveManager] ERROR: could not load game -- " + e.getMessage());
        }
        return resultTemp;
    }

    public String[] listAllSaves() {
        File dir = new File(".");
        File[] matchingFiles = dir.listFiles((d, name) -> name.endsWith("_save.dat"));
        if (matchingFiles == null || matchingFiles.length == 0) return new String[0];
        String[] resultTemp = new String[matchingFiles.length];
        for (int i = 0; i < matchingFiles.length; i++) {
            String fname = matchingFiles[i].getName();
            resultTemp[i] = fname.substring(0, fname.length() - "_save.dat".length());
        }
        return resultTemp;
    }

    public boolean saveExists(String playerName) {
        return new File(playerName + "_save.dat").exists();
    }
}
