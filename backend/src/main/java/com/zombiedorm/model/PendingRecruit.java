package com.zombiedorm.model;

import java.util.UUID;

public class PendingRecruit {

    private String id;
    private Survivor survivor;
    private String source;

    public PendingRecruit() {
    }

    public static PendingRecruit create(String source) {
        PendingRecruit recruit = new PendingRecruit();
        recruit.id = "pending-" + UUID.randomUUID();
        recruit.survivor = Survivor.createRecruit();
        recruit.source = source;
        return recruit;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Survivor getSurvivor() { return survivor; }
    public void setSurvivor(Survivor survivor) { this.survivor = survivor; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
