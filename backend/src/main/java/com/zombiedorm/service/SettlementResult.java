package com.zombiedorm.service;

import com.zombiedorm.model.GameState;
import com.zombiedorm.model.InfectionStage;
import com.zombiedorm.model.ResourceStock;
import com.zombiedorm.model.Survivor;

import java.util.ArrayList;
import java.util.List;

public class SettlementResult {

    private final List<String> logs = new ArrayList<>();
    private int foodConsumed;
    private int waterConsumed;
    private int medicineConsumed;
    private int foodRequired;
    private int waterRequired;

    public List<String> getLogs() { return logs; }
    public int getFoodConsumed() { return foodConsumed; }
    public int getWaterConsumed() { return waterConsumed; }
    public int getMedicineConsumed() { return medicineConsumed; }
    public int getFoodRequired() { return foodRequired; }
    public int getWaterRequired() { return waterRequired; }

    void addLog(String log) { logs.add(log); }
    void setFoodConsumed(int v) { foodConsumed = v; }
    void setWaterConsumed(int v) { waterConsumed = v; }
    void setMedicineConsumed(int v) { medicineConsumed = v; }
    void setFoodRequired(int v) { foodRequired = v; }
    void setWaterRequired(int v) { waterRequired = v; }
}
