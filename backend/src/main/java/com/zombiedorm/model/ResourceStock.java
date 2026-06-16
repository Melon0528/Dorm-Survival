package com.zombiedorm.model;

public class ResourceStock {

    private int food;
    private int water;
    private int medicine;
    private int bandage;
    private int battery;
    private int toolbox;
    private int parts;
    private int gasoline;
    private int maxCapacity;

    public ResourceStock() {
    }

    public static ResourceStock initial() {
        ResourceStock stock = new ResourceStock();
        stock.food = 12;
        stock.water = 15;
        stock.medicine = 3;
        stock.bandage = 2;
        stock.battery = 2;
        stock.toolbox = 1;
        stock.parts = 0;
        stock.gasoline = 0;
        stock.maxCapacity = 50;
        return stock;
    }

    public int getFood() { return food; }
    public void setFood(int food) { this.food = food; }
    public int getWater() { return water; }
    public void setWater(int water) { this.water = water; }
    public int getMedicine() { return medicine; }
    public void setMedicine(int medicine) { this.medicine = medicine; }
    public int getBandage() { return bandage; }
    public void setBandage(int bandage) { this.bandage = bandage; }
    public int getBattery() { return battery; }
    public void setBattery(int battery) { this.battery = battery; }
    public int getToolbox() { return toolbox; }
    public void setToolbox(int toolbox) { this.toolbox = toolbox; }
    public int getParts() { return parts; }
    public void setParts(int parts) { this.parts = parts; }
    public int getGasoline() { return gasoline; }
    public void setGasoline(int gasoline) { this.gasoline = gasoline; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
}
