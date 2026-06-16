package com.zombiedorm.dto;

import com.zombiedorm.model.DormEvent;

import java.util.List;

public class DormEventDto {

    private String id;
    private String title;
    private String description;
    private List<String> choices;

    public static DormEventDto from(DormEvent event) {
        if (event == null) {
            return null;
        }
        DormEventDto dto = new DormEventDto();
        dto.id = event.getId();
        dto.title = event.getTitle();
        dto.description = event.getDescription();
        dto.choices = event.getChoices();
        return dto;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<String> getChoices() { return choices; }
}
