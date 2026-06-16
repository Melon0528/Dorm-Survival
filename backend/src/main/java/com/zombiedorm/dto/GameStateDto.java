package com.zombiedorm.dto;

import com.zombiedorm.model.GameState;
import com.zombiedorm.model.ResourceStock;
import com.zombiedorm.model.CharacterRole;
import com.zombiedorm.model.DormRoomProgress;
import com.zombiedorm.model.Expedition;
import com.zombiedorm.model.PendingRecruit;
import com.zombiedorm.service.ExplorationService;
import com.zombiedorm.service.ResourceService;

import java.util.List;

public class GameStateDto {

    private String gameId;
    private int day;
    private int maxDays;
    private int bookPage;
    private String bookPageName;
    private String bookPageDescription;
    private String phase;
    private String phaseDisplayName;
    private String phaseDescription;
    private List<SurvivorDto> survivors;
    private ResourceDto resources;
    private String narrative;
    private boolean gameOver;
    private String ending;
    private String coreTheme;
    private List<String> settlementLogs;
    private List<String> explorationLogs;
    private List<String> eventLogs;
    private List<String> resourceWarnings;
    private int dailyFoodNeed;
    private int dailyWaterNeed;
    private List<String> foodRecipients;
    private List<String> waterRecipients;
    private List<String> medicineRecipients;
    private boolean needsRationAssignment;
    private DormEventDto currentEvent;
    private boolean eventResolved;
    private List<LocationDto> locations;
    private ExpeditionDto activeExpedition;
    private List<ExpeditionDto> activeExpeditions;
    private List<PendingRecruitDto> pendingRecruits;
    private List<DormRoomDto> dormRooms;
    private int dormCapacity;
    private int dormOccupancy;
    private int unlockedDormRooms;
    private int currentFloor;
    private String backgroundImage;

    public static GameStateDto from(GameState state, ResourceService resourceService,
                                    ExplorationService explorationService) {
        GameStateDto dto = new GameStateDto();
        dto.gameId = state.getGameId();
        dto.day = state.getDay();
        dto.maxDays = state.getMaxDays();
        dto.bookPage = state.getBookPage().getPageNumber();
        dto.bookPageName = state.getBookPage().getDisplayName();
        dto.bookPageDescription = state.getBookPage().getDescription();
        dto.phase = state.getBookPage().name();
        dto.phaseDisplayName = state.getBookPage().getDisplayName();
        dto.phaseDescription = state.getBookPage().getDescription();
        dto.survivors = state.getSurvivors().stream().map(SurvivorDto::from).toList();
        dto.resources = ResourceDto.from(state.getResources());
        dto.narrative = state.getNarrative();
        dto.gameOver = state.isGameOver();
        dto.ending = state.getEnding();
        dto.coreTheme = "你不一定死于丧尸，更可能死于错误的决策和人性的选择。";
        dto.settlementLogs = state.getSettlementLogs();
        dto.explorationLogs = state.getExplorationLogs();
        dto.eventLogs = state.getEventLogs();
        dto.dailyFoodNeed = resourceService.getDailyFoodNeed(state);
        dto.dailyWaterNeed = resourceService.getDailyWaterNeed(state);
        dto.resourceWarnings = resourceService.getResourceWarnings(state);
        dto.foodRecipients = state.getFoodRecipients();
        dto.waterRecipients = state.getWaterRecipients();
        dto.medicineRecipients = state.getMedicineRecipients();
        dto.needsRationAssignment = state.getBookPage().name().equals("RATION");
        dto.currentEvent = DormEventDto.from(state.getCurrentEvent());
        dto.eventResolved = state.isEventResolved();
        dto.activeExpedition = ExpeditionDto.from(state.getActiveExpedition());
        dto.activeExpeditions = state.getActiveExpeditions().stream().map(ExpeditionDto::from).toList();
        dto.pendingRecruits = state.getPendingRecruits().stream().map(PendingRecruitDto::from).toList();
        dto.dormRooms = state.getFloorRooms().stream().map(DormRoomDto::from).toList();
        dto.dormCapacity = state.getDormCapacity();
        dto.dormOccupancy = state.getDormOccupancy();
        dto.unlockedDormRooms = state.getUnlockedDormRooms();
        dto.currentFloor = state.getCurrentFloor();
        dto.backgroundImage = backgroundFor(state.getActiveExpedition());
        dto.locations = explorationService.listLocations().stream()
                .map(l -> new LocationDto(l.id(), l.name(), l.trait(), l.danger(), l.searchDays()))
                .toList();
        return dto;
    }

    private static String backgroundFor(Expedition expedition) {
        if (expedition == null || expedition.getRole() == null) {
            return "/backgrounds/default.png";
        }
        return switch (expedition.getRole()) {
            case PROGRAMMER -> "/backgrounds/programmer.jpg";
            case ATHLETE -> "/backgrounds/athlete.jpg";
            case SCHOLAR -> "/backgrounds/scholar.jpg";
            case SOCIALITE -> "/backgrounds/socialite.jpg";
        };
    }

    public String getGameId() { return gameId; }
    public int getDay() { return day; }
    public int getMaxDays() { return maxDays; }
    public int getBookPage() { return bookPage; }
    public String getBookPageName() { return bookPageName; }
    public String getBookPageDescription() { return bookPageDescription; }
    public String getPhase() { return phase; }
    public String getPhaseDisplayName() { return phaseDisplayName; }
    public String getPhaseDescription() { return phaseDescription; }
    public List<SurvivorDto> getSurvivors() { return survivors; }
    public ResourceDto getResources() { return resources; }
    public String getNarrative() { return narrative; }
    public boolean isGameOver() { return gameOver; }
    public String getEnding() { return ending; }
    public String getCoreTheme() { return coreTheme; }
    public List<String> getSettlementLogs() { return settlementLogs; }
    public List<String> getExplorationLogs() { return explorationLogs; }
    public List<String> getEventLogs() { return eventLogs; }
    public List<String> getResourceWarnings() { return resourceWarnings; }
    public int getDailyFoodNeed() { return dailyFoodNeed; }
    public int getDailyWaterNeed() { return dailyWaterNeed; }
    public List<String> getFoodRecipients() { return foodRecipients; }
    public List<String> getWaterRecipients() { return waterRecipients; }
    public List<String> getMedicineRecipients() { return medicineRecipients; }
    public boolean isNeedsRationAssignment() { return needsRationAssignment; }
    public DormEventDto getCurrentEvent() { return currentEvent; }
    public boolean isEventResolved() { return eventResolved; }
    public List<LocationDto> getLocations() { return locations; }
    public ExpeditionDto getActiveExpedition() { return activeExpedition; }
    public List<ExpeditionDto> getActiveExpeditions() { return activeExpeditions; }
    public List<PendingRecruitDto> getPendingRecruits() { return pendingRecruits; }
    public List<DormRoomDto> getDormRooms() { return dormRooms; }
    public int getDormCapacity() { return dormCapacity; }
    public int getDormOccupancy() { return dormOccupancy; }
    public int getUnlockedDormRooms() { return unlockedDormRooms; }
    public int getCurrentFloor() { return currentFloor; }
    public String getBackgroundImage() { return backgroundImage; }

    public static class ExpeditionDto {
        private String survivorId;
        private String survivorName;
        private String role;
        private String roleDisplayName;
        private String actionType;
        private String locationName;
        private Integer clearingRoomNumber;
        private int daysRemaining;
        private int totalDays;
        private List<String> carriedItems;

        public static ExpeditionDto from(Expedition expedition) {
            if (expedition == null) {
                return null;
            }
            ExpeditionDto dto = new ExpeditionDto();
            dto.survivorId = expedition.getSurvivorId();
            dto.survivorName = expedition.getSurvivorName();
            CharacterRole role = expedition.getRole();
            dto.role = role != null ? role.name() : "";
            dto.roleDisplayName = role != null ? role.getDisplayName() : "";
            dto.actionType = expedition.getActionType();
            dto.locationName = expedition.getLocation() != null
                    ? expedition.getLocation().getDisplayName()
                    : "宿舍清理";
            dto.clearingRoomNumber = expedition.getClearingRoomNumber();
            dto.daysRemaining = expedition.getDaysRemaining();
            dto.totalDays = expedition.getTotalDays();
            dto.carriedItems = expedition.getCarriedItems();
            return dto;
        }

        public String getSurvivorId() { return survivorId; }
        public String getSurvivorName() { return survivorName; }
        public String getRole() { return role; }
        public String getRoleDisplayName() { return roleDisplayName; }
        public String getActionType() { return actionType; }
        public String getLocationName() { return locationName; }
        public Integer getClearingRoomNumber() { return clearingRoomNumber; }
        public int getDaysRemaining() { return daysRemaining; }
        public int getTotalDays() { return totalDays; }
        public List<String> getCarriedItems() { return carriedItems; }
    }

    public static class PendingRecruitDto {
        private String id;
        private String source;
        private SurvivorDto survivor;

        public static PendingRecruitDto from(PendingRecruit recruit) {
            PendingRecruitDto dto = new PendingRecruitDto();
            dto.id = recruit.getId();
            dto.source = recruit.getSource();
            dto.survivor = SurvivorDto.from(recruit.getSurvivor());
            return dto;
        }

        public String getId() { return id; }
        public String getSource() { return source; }
        public SurvivorDto getSurvivor() { return survivor; }
    }

    public static class DormRoomDto {
        private int floor;
        private int roomNumber;
        private String roomLabel;
        private int clearingProgress;
        private boolean unlocked;

        public static DormRoomDto from(DormRoomProgress room) {
            DormRoomDto dto = new DormRoomDto();
            dto.floor = room.getFloor();
            dto.roomNumber = room.getRoomNumber();
            dto.roomLabel = room.getRoomLabel();
            dto.clearingProgress = room.getClearingProgress();
            dto.unlocked = room.isUnlocked();
            return dto;
        }

        public int getFloor() { return floor; }
        public int getRoomNumber() { return roomNumber; }
        public String getRoomLabel() { return roomLabel; }
        public int getClearingProgress() { return clearingProgress; }
        public boolean isUnlocked() { return unlocked; }
    }

    public static class LocationDto {
        private String id;
        private String name;
        private String trait;
        private int danger;
        private int searchDays;

        public LocationDto(String id, String name, String trait, int danger, int searchDays) {
            this.id = id;
            this.name = name;
            this.trait = trait;
            this.danger = danger;
            this.searchDays = searchDays;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getTrait() { return trait; }
        public int getDanger() { return danger; }
        public int getSearchDays() { return searchDays; }
    }

    public static class ResourceDto {
        private int food;
        private int water;
        private int medicine;
        private int bandage;
        private int battery;
        private int toolbox;
        private int parts;
        private int gasoline;
        private int maxCapacity;

        public static ResourceDto from(ResourceStock stock) {
            ResourceDto dto = new ResourceDto();
            dto.food = stock.getFood();
            dto.water = stock.getWater();
            dto.medicine = stock.getMedicine();
            dto.bandage = stock.getBandage();
            dto.battery = stock.getBattery();
            dto.toolbox = stock.getToolbox();
            dto.parts = stock.getParts();
            dto.gasoline = stock.getGasoline();
            dto.maxCapacity = stock.getMaxCapacity();
            return dto;
        }

        public int getFood() { return food; }
        public int getWater() { return water; }
        public int getMedicine() { return medicine; }
        public int getBandage() { return bandage; }
        public int getBattery() { return battery; }
        public int getToolbox() { return toolbox; }
        public int getParts() { return parts; }
        public int getGasoline() { return gasoline; }
        public int getMaxCapacity() { return maxCapacity; }
    }
}
