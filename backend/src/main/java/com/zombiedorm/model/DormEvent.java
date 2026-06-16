package com.zombiedorm.model;

import java.util.ArrayList;
import java.util.List;

public class DormEvent {

    private String id;
    private String title;
    private String description;
    private List<String> choices = new ArrayList<>();

    public DormEvent() {
    }

    public DormEvent(String id, String title, String description, List<String> choices) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.choices = choices;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getChoices() { return choices; }
    public void setChoices(List<String> choices) { this.choices = choices; }
}
