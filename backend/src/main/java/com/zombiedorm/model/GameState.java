package com.zombiedorm.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GameState {

    public static final int ROOMS_PER_FLOOR = 5;
    public static final int SURVIVORS_PER_ROOM = 4;

    private String gameId;
    private int day;
    private int maxDays;
    private BookPage bookPage;
    private List<Survivor> survivors;
    private ResourceStock resources;
    private String narrative;
    private boolean gameOver;
    private String ending;
    private List<String> settlementLogs;
    private List<String> explorationLogs;
    private List<String> eventLogs;
    private List<String> treatmentLogs;
    private List<String> foodRecipients;
    private List<String> waterRecipients;
    private List<String> medicineRecipients;
    private DormEvent currentEvent;
    private boolean eventResolved;
    private List<Expedition> activeExpeditions;
    private List<PendingRecruit> pendingRecruits;
    private int currentFloor;
    private List<DormRoomProgress> floorRooms;

    public GameState() {
        this.settlementLogs = new ArrayList<>();
        this.explorationLogs = new ArrayList<>();
        this.eventLogs = new ArrayList<>();
        this.treatmentLogs = new ArrayList<>();
        this.foodRecipients = new ArrayList<>();
        this.waterRecipients = new ArrayList<>();
        this.medicineRecipients = new ArrayList<>();
        this.activeExpeditions = new ArrayList<>();
        this.pendingRecruits = new ArrayList<>();
        this.currentFloor = 2;
        this.floorRooms = createInitialFloorRooms();
    }

    public static GameState newGame() {
        GameState state = new GameState();
        state.gameId = UUID.randomUUID().toString();
        state.day = 1;
        state.maxDays = 30;
        state.bookPage = BookPage.SETTLEMENT;
        state.survivors = createDefaultSurvivors();
        state.resources = ResourceStock.initial();
        state.narrative = "病毒爆发，学校封闭。翻开生存日记，每一天都是四页故事。";
        state.gameOver = false;
        state.ending = null;
        state.settlementLogs = new ArrayList<>(List.of(
                "第 0 夜：你们刚刚锁好宿舍门，外面传来混乱的尖叫声。",
                "物资清点完成，求生日记从今日起正式翻开。"
        ));
        state.explorationLogs = new ArrayList<>();
        state.eventLogs = new ArrayList<>();
        state.treatmentLogs = new ArrayList<>();
        state.foodRecipients = new ArrayList<>();
        state.waterRecipients = new ArrayList<>();
        state.medicineRecipients = new ArrayList<>();
        state.eventResolved = false;
        state.activeExpeditions = new ArrayList<>();
        state.pendingRecruits = new ArrayList<>();
        state.currentFloor = 2;
        state.floorRooms = createInitialFloorRooms();
        return state;
    }

    public void clearDailyPlans() {
        this.foodRecipients = new ArrayList<>();
        this.waterRecipients = new ArrayList<>();
        this.medicineRecipients = new ArrayList<>();
        this.explorationLogs = new ArrayList<>();
        this.eventLogs = new ArrayList<>();
        this.treatmentLogs = new ArrayList<>();
        this.currentEvent = null;
        this.eventResolved = false;
    }

    public void clearRations() {
        this.foodRecipients = new ArrayList<>();
        this.waterRecipients = new ArrayList<>();
        this.medicineRecipients = new ArrayList<>();
    }

    private static List<Survivor> createDefaultSurvivors() {
        return List.of(
                Survivor.createDefault(CharacterRole.PROGRAMMER, "小陈"),
                Survivor.createDefault(CharacterRole.ATHLETE, "大刘"),
                Survivor.createDefault(CharacterRole.SCHOLAR, "小林"),
                Survivor.createDefault(CharacterRole.SOCIALITE, "阿杰")
        );
    }

    private static List<DormRoomProgress> createInitialFloorRooms() {
        List<DormRoomProgress> rooms = new ArrayList<>();
        rooms.add(new DormRoomProgress(2, 1, 100, true));
        for (int i = 2; i <= ROOMS_PER_FLOOR; i++) {
            rooms.add(new DormRoomProgress(2, i, 0, false));
        }
        return rooms;
    }

    public int getUnlockedDormRooms() {
        return (int) floorRooms.stream().filter(DormRoomProgress::isUnlocked).count();
    }

    public int getDormCapacity() {
        return getUnlockedDormRooms() * SURVIVORS_PER_ROOM;
    }

    public int getDormOccupancy() {
        return (int) survivors.stream().filter(Survivor::isAlive).count();
    }

    public DormRoomProgress getNextLockedRoom() {
        return floorRooms.stream()
                .filter(room -> !room.isUnlocked())
                .findFirst()
                .orElse(null);
    }

    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }
    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }
    public int getMaxDays() { return maxDays; }
    public void setMaxDays(int maxDays) { this.maxDays = maxDays; }
    public BookPage getBookPage() { return bookPage; }
    public void setBookPage(BookPage bookPage) { this.bookPage = bookPage; }
    public List<Survivor> getSurvivors() { return survivors; }
    public void setSurvivors(List<Survivor> survivors) { this.survivors = survivors; }
    public ResourceStock getResources() { return resources; }
    public void setResources(ResourceStock resources) { this.resources = resources; }
    public String getNarrative() { return narrative; }
    public void setNarrative(String narrative) { this.narrative = narrative; }
    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
    public String getEnding() { return ending; }
    public void setEnding(String ending) { this.ending = ending; }
    public List<String> getSettlementLogs() { return settlementLogs; }
    public void setSettlementLogs(List<String> settlementLogs) { this.settlementLogs = settlementLogs; }
    public List<String> getExplorationLogs() { return explorationLogs; }
    public void setExplorationLogs(List<String> explorationLogs) { this.explorationLogs = explorationLogs; }
    public List<String> getEventLogs() { return eventLogs; }
    public void setEventLogs(List<String> eventLogs) { this.eventLogs = eventLogs; }
    public List<String> getTreatmentLogs() { return treatmentLogs; }
    public void setTreatmentLogs(List<String> treatmentLogs) { this.treatmentLogs = treatmentLogs; }
    public List<String> getFoodRecipients() { return foodRecipients; }
    public void setFoodRecipients(List<String> foodRecipients) { this.foodRecipients = foodRecipients; }
    public List<String> getWaterRecipients() { return waterRecipients; }
    public void setWaterRecipients(List<String> waterRecipients) { this.waterRecipients = waterRecipients; }
    public List<String> getMedicineRecipients() { return medicineRecipients; }
    public void setMedicineRecipients(List<String> medicineRecipients) { this.medicineRecipients = medicineRecipients; }
    public DormEvent getCurrentEvent() { return currentEvent; }
    public void setCurrentEvent(DormEvent currentEvent) { this.currentEvent = currentEvent; }
    public boolean isEventResolved() { return eventResolved; }
    public void setEventResolved(boolean eventResolved) { this.eventResolved = eventResolved; }
    public Expedition getActiveExpedition() {
        return activeExpeditions.isEmpty() ? null : activeExpeditions.get(0);
    }
    public void setActiveExpedition(Expedition activeExpedition) {
        this.activeExpeditions = new ArrayList<>();
        if (activeExpedition != null) {
            this.activeExpeditions.add(activeExpedition);
        }
    }
    public List<Expedition> getActiveExpeditions() { return activeExpeditions; }
    public void setActiveExpeditions(List<Expedition> activeExpeditions) {
        this.activeExpeditions = activeExpeditions != null ? activeExpeditions : new ArrayList<>();
    }
    public List<PendingRecruit> getPendingRecruits() { return pendingRecruits; }
    public void setPendingRecruits(List<PendingRecruit> pendingRecruits) {
        this.pendingRecruits = pendingRecruits != null ? pendingRecruits : new ArrayList<>();
    }
    public int getCurrentFloor() { return currentFloor; }
    public void setCurrentFloor(int currentFloor) { this.currentFloor = currentFloor; }
    public List<DormRoomProgress> getFloorRooms() { return floorRooms; }
    public void setFloorRooms(List<DormRoomProgress> floorRooms) {
        this.floorRooms = floorRooms != null ? floorRooms : createInitialFloorRooms();
    }
}
