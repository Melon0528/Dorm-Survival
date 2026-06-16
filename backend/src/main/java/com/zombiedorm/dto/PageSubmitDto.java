package com.zombiedorm.dto;

import java.util.ArrayList;
import java.util.List;

public class PageSubmitDto {

    private RationRequestDto ration;
    private ExplorationRequestDto exploration;
    private Integer eventChoiceIndex;

    public RationRequestDto getRation() { return ration; }
    public void setRation(RationRequestDto ration) { this.ration = ration; }
    public ExplorationRequestDto getExploration() { return exploration; }
    public void setExploration(ExplorationRequestDto exploration) { this.exploration = exploration; }
    public Integer getEventChoiceIndex() { return eventChoiceIndex; }
    public void setEventChoiceIndex(Integer eventChoiceIndex) { this.eventChoiceIndex = eventChoiceIndex; }

    public static class ExplorationRequestDto {
        private String actionType = "CAMPUS_SEARCH";
        private String survivorId;
        private String location;
        private List<String> carriedItems = new ArrayList<>();

        public String getActionType() { return actionType; }
        public void setActionType(String actionType) {
            this.actionType = actionType != null ? actionType : "CAMPUS_SEARCH";
        }
        public String getSurvivorId() { return survivorId; }
        public void setSurvivorId(String survivorId) { this.survivorId = survivorId; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public List<String> getCarriedItems() { return carriedItems; }
        public void setCarriedItems(List<String> carriedItems) {
            this.carriedItems = carriedItems != null ? carriedItems : new ArrayList<>();
        }
    }
}
