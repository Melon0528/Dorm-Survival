package com.zombiedorm.dto;

import java.util.ArrayList;
import java.util.List;

public class RationRequestDto {

    private List<String> foodRecipientIds = new ArrayList<>();
    private List<String> waterRecipientIds = new ArrayList<>();
    private List<String> medicineRecipientIds = new ArrayList<>();

    public List<String> getFoodRecipientIds() { return foodRecipientIds; }
    public void setFoodRecipientIds(List<String> foodRecipientIds) {
        this.foodRecipientIds = foodRecipientIds != null ? foodRecipientIds : new ArrayList<>();
    }

    public List<String> getWaterRecipientIds() { return waterRecipientIds; }
    public void setWaterRecipientIds(List<String> waterRecipientIds) {
        this.waterRecipientIds = waterRecipientIds != null ? waterRecipientIds : new ArrayList<>();
    }

    public List<String> getMedicineRecipientIds() { return medicineRecipientIds; }
    public void setMedicineRecipientIds(List<String> medicineRecipientIds) {
        this.medicineRecipientIds = medicineRecipientIds != null ? medicineRecipientIds : new ArrayList<>();
    }
}
