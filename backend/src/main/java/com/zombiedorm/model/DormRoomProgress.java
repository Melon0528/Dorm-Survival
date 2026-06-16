package com.zombiedorm.model;

public class DormRoomProgress {

    private int floor;
    private int roomNumber;
    private int clearingProgress;
    private boolean unlocked;

    public DormRoomProgress() {
    }

    public DormRoomProgress(int floor, int roomNumber, int clearingProgress, boolean unlocked) {
        this.floor = floor;
        this.roomNumber = roomNumber;
        this.clearingProgress = clearingProgress;
        this.unlocked = unlocked;
    }

    public void addProgress(int amount) {
        this.clearingProgress = Math.min(100, this.clearingProgress + amount);
        if (this.clearingProgress >= 100) {
            this.unlocked = true;
        }
    }

    public String getRoomLabel() {
        return floor + "0" + roomNumber;
    }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public int getRoomNumber() { return roomNumber; }
    public void setRoomNumber(int roomNumber) { this.roomNumber = roomNumber; }
    public int getClearingProgress() { return clearingProgress; }
    public void setClearingProgress(int clearingProgress) { this.clearingProgress = clearingProgress; }
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
}
