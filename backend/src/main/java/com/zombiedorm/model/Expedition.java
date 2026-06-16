package com.zombiedorm.model;

import java.util.ArrayList;
import java.util.List;

public class Expedition {

    public static final String ACTION_CAMPUS_SEARCH = "CAMPUS_SEARCH";
    public static final String ACTION_DORM_CLEARING = "DORM_CLEARING";

    private String survivorId;
    private String survivorName;
    private CharacterRole role;
    private String actionType = ACTION_CAMPUS_SEARCH;
    private CampusLocation location;
    private Integer clearingRoomNumber;
    private int daysRemaining;
    private int totalDays;
    private List<String> carriedItems = new ArrayList<>();

    public String getSurvivorId() { return survivorId; }
    public void setSurvivorId(String survivorId) { this.survivorId = survivorId; }
    public String getSurvivorName() { return survivorName; }
    public void setSurvivorName(String survivorName) { this.survivorName = survivorName; }
    public CharacterRole getRole() { return role; }
    public void setRole(CharacterRole role) { this.role = role; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public CampusLocation getLocation() { return location; }
    public void setLocation(CampusLocation location) { this.location = location; }
    public Integer getClearingRoomNumber() { return clearingRoomNumber; }
    public void setClearingRoomNumber(Integer clearingRoomNumber) { this.clearingRoomNumber = clearingRoomNumber; }
    public int getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(int daysRemaining) { this.daysRemaining = daysRemaining; }
    public int getTotalDays() { return totalDays; }
    public void setTotalDays(int totalDays) { this.totalDays = totalDays; }
    public List<String> getCarriedItems() { return carriedItems; }
    public void setCarriedItems(List<String> carriedItems) {
        this.carriedItems = carriedItems != null ? carriedItems : new ArrayList<>();
    }
}
