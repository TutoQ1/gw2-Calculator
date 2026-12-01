package org.example.demo.entity;

public class CurrenciesFixed implements Valorization<CurrenciesFixed> {

    private double gold;
    private double silver;
    private double copper;

    public double getGold() {
        return gold;
    }

    public void setGold(double gold) {
        this.gold = gold;
    }

    public double getSilver() {
        return silver;
    }

    public void setSilver(double silver) {
        this.silver = silver;
    }

    public double getCopper() {
        return copper;
    }

    public void setCopper(double copper) {
        this.copper = copper;
    }

    @Override
    public CurrenciesFixed giveValue() {
        return null;
    }

    @Override
    public CurrenciesFixed sumValues() {
        return null;
    }

    @Override
    public CurrenciesFixed subtractValues() {
        return null;
    }

    @Override
    public CurrenciesFixed multiplyValues() {
        return null;
    }

    @Override
    public double valueInStacks() {
        return 0;
    }
}
