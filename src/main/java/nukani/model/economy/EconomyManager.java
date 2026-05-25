package nukani.model.economy;

import java.util.ArrayList;
import java.util.List;

public class EconomyManager {

    private double capital;
    private List<Good> goodsList;

    public EconomyManager(double startingCapital) {
        this.capital = startingCapital;
        this.goodsList = new ArrayList<>();
        goodsList.add(Good.coal());
        goodsList.add(Good.timber());
        goodsList.add(Good.steel());
        goodsList.add(Good.passengers());
    }

    public void processTransaction(double amount) {
        capital += amount;
    }

    public void deductCapital(double amount) {
        capital -= amount;
    }

    public boolean checkBankruptcy() {
        return capital <= 0;
    }

    public boolean isNearBankruptcy() {
        return capital > 0 && capital < 500;
    }

    public double getCapital() {
        return capital;
    }

    public List<Good> getGoodsList() {
        return goodsList;
    }
}
