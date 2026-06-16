package com.zombiedorm.service;

import com.zombiedorm.dto.RationRequestDto;
import com.zombiedorm.model.GameState;
import com.zombiedorm.model.InfectionStage;
import com.zombiedorm.model.ResourceStock;
import com.zombiedorm.model.Survivor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResourceService {

    private static final int STARVATION_DAMAGE = 15;
    private static final int DEHYDRATION_DAMAGE = 10;
    private static final int UNMEDICATED_FEVER_DAMAGE = 8;

    public List<String> validateAndSaveRation(GameState state, RationRequestDto ration) {
        List<String> treatmentLogs = new ArrayList<>();
        List<String> foodIds = distinctIds(ration.getFoodRecipientIds());
        List<String> waterIds = distinctIds(ration.getWaterRecipientIds());
        List<String> medicineIds = distinctIds(ration.getMedicineRecipientIds());
        ResourceStock stock = state.getResources();

        Set<String> aliveIds = state.getSurvivors().stream()
                .filter(Survivor::isAlive)
                .filter(Survivor::isInDorm)
                .map(Survivor::getId)
                .collect(Collectors.toSet());

        for (String id : foodIds) {
            if (!aliveIds.contains(id)) {
                throw new IllegalArgumentException("分配对象无效或已死亡: " + id);
            }
        }
        for (String id : waterIds) {
            if (!aliveIds.contains(id)) {
                throw new IllegalArgumentException("分配对象无效或已死亡: " + id);
            }
        }
        for (String id : medicineIds) {
            Survivor survivor = state.getSurvivors().stream()
                    .filter(s -> s.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("用药对象不存在: " + id));
            if (!aliveIds.contains(id)) {
                throw new IllegalArgumentException("用药对象无效、已死亡或不在宿舍: " + id);
            }
            if (!canCureWithMedicine(survivor)) {
                throw new IllegalArgumentException(survivor.getName() + " 当前不需要或无法用药清除感染");
            }
        }

        if (foodIds.size() > stock.getFood()) {
            throw new IllegalArgumentException(
                    String.format("食物不足：库存 %d 份，却分配给 %d 人", stock.getFood(), foodIds.size()));
        }
        if (waterIds.size() > stock.getWater()) {
            throw new IllegalArgumentException(
                    String.format("饮用水不足：库存 %d 份，却分配给 %d 人", stock.getWater(), waterIds.size()));
        }
        if (medicineIds.size() > stock.getMedicine()) {
            throw new IllegalArgumentException(
                    String.format("药品不足：库存 %d 份，却准备给 %d 人用药", stock.getMedicine(), medicineIds.size()));
        }

        state.setFoodRecipients(foodIds);
        state.setWaterRecipients(waterIds);
        state.setMedicineRecipients(medicineIds);

        for (String id : medicineIds) {
            Survivor survivor = state.getSurvivors().stream()
                    .filter(s -> s.getId().equals(id))
                    .findFirst()
                    .orElseThrow();
            stock.setMedicine(stock.getMedicine() - 1);
            InfectionStage oldStage = survivor.getInfectionStage();
            survivor.setInfectionStage(InfectionStage.NONE);
            survivor.setStatusMessage("服用药品，感染症状已清除");
            treatmentLogs.add(survivor.getName() + " 使用 1 份药品，"
                    + oldStage.getDisplayName() + " 已清除。");
        }
        return treatmentLogs;
    }

    public SettlementResult settleNight(GameState state) {
        SettlementResult result = new SettlementResult();
        ResourceStock stock = state.getResources();
        List<Survivor> alive = state.getSurvivors().stream()
                .filter(Survivor::isAlive)
                .filter(Survivor::isInDorm)
                .toList();

        if (alive.isEmpty()) {
            result.addLog("宿舍内暂无成员需要分配口粮。");
            return result;
        }

        List<String> foodIds = state.getFoodRecipients() != null ? state.getFoodRecipients() : List.of();
        List<String> waterIds = state.getWaterRecipients() != null ? state.getWaterRecipients() : List.of();
        List<String> medicineIds = state.getMedicineRecipients() != null ? state.getMedicineRecipients() : List.of();
        Set<String> foodSet = new HashSet<>(foodIds);
        Set<String> waterSet = new HashSet<>(waterIds);
        Set<String> medicineSet = new HashSet<>(medicineIds);

        result.setFoodRequired(foodIds.size());
        result.setWaterRequired(waterIds.size());

        int foodUsed = 0;
        int waterUsed = 0;

        for (Survivor survivor : alive) {
            if (foodSet.contains(survivor.getId())) {
                stock.setFood(stock.getFood() - 1);
                foodUsed++;
                survivor.setHungerDays(0);
                result.addLog(survivor.getName() + " 吃到了 1 份食物。");
            } else {
                survivor.setHungerDays(survivor.getHungerDays() + 1);
                applyDamage(survivor, STARVATION_DAMAGE);
                survivor.setStatusMessage("今天没有分到食物，饥肠辘辘");
                result.addLog(survivor.getName() + " 没有分到食物，饥饿 -" + STARVATION_DAMAGE);
            }
        }

        for (Survivor survivor : alive) {
            if (!survivor.isAlive()) {
                continue;
            }
            if (waterSet.contains(survivor.getId())) {
                stock.setWater(stock.getWater() - 1);
                waterUsed++;
                survivor.setThirstDays(0);
                if (foodSet.contains(survivor.getId())) {
                    survivor.setStatusMessage("吃饱喝足");
                }
                result.addLog(survivor.getName() + " 喝到了 1 份饮用水。");
            } else {
                survivor.setThirstDays(survivor.getThirstDays() + 1);
                applyDamage(survivor, DEHYDRATION_DAMAGE);
                if (foodSet.contains(survivor.getId())) {
                    survivor.setStatusMessage("吃了食物但没分到水，严重口渴");
                } else {
                    survivor.setStatusMessage("饥寒交迫，食物和水都没有分到");
                }
                result.addLog(survivor.getName() + " 没有分到饮用水，脱水 -" + DEHYDRATION_DAMAGE);
            }
        }

        result.setFoodConsumed(foodUsed);
        result.setWaterConsumed(waterUsed);
        result.addLog(String.format("本日消耗：食物 %d 份，饮用水 %d 份。", foodUsed, waterUsed));

        int medicineUsed = 0;
        for (Survivor survivor : alive) {
            if (!survivor.isAlive()) {
                continue;
            }
            if (medicineSet.contains(survivor.getId()) && canCureWithMedicine(survivor)) {
                stock.setMedicine(stock.getMedicine() - 1);
                medicineUsed++;
                survivor.setInfectionStage(InfectionStage.NONE);
                survivor.setStatusMessage("服用药品，感染症状已清除");
                result.addLog(survivor.getName() + " 使用 1 份药品，感染已清除。");
            } else if (needsMedicine(survivor)) {
                applyDamage(survivor, UNMEDICATED_FEVER_DAMAGE);
                survivor.setStatusMessage("发烧恶化，缺乏药品");
                result.addLog(survivor.getName() + " 因缺少药品，健康值 -" + UNMEDICATED_FEVER_DAMAGE);
            } else if (survivor.isAlive()
                    && foodSet.contains(survivor.getId())
                    && waterSet.contains(survivor.getId())
                    && survivor.getInfectionStage() == InfectionStage.NONE) {
                survivor.setStatusMessage("状态良好");
            }
        }
        result.setMedicineConsumed(medicineUsed);

        checkDeaths(state, result);
        return result;
    }

    private List<String> distinctIds(List<String> ids) {
        if (ids == null) {
            return new ArrayList<>();
        }
        return ids.stream().distinct().toList();
    }

    private boolean needsMedicine(Survivor survivor) {
        InfectionStage stage = survivor.getInfectionStage();
        return stage == InfectionStage.FEVER || stage == InfectionStage.WORSENING;
    }

    private boolean canCureWithMedicine(Survivor survivor) {
        InfectionStage stage = survivor.getInfectionStage();
        return stage == InfectionStage.INCUBATION
                || stage == InfectionStage.FEVER
                || stage == InfectionStage.WORSENING;
    }

    private void applyDamage(Survivor survivor, int damage) {
        survivor.setHealth(Math.max(0, survivor.getHealth() - damage));
        if (survivor.getHealth() <= 0) {
            survivor.setAlive(false);
            survivor.setStatusMessage("因资源匮乏或伤病过重而死亡");
        }
    }

    private void checkDeaths(GameState state, SettlementResult result) {
        long aliveCount = state.getSurvivors().stream().filter(Survivor::isAlive).count();
        if (aliveCount == 0) {
            state.setGameOver(true);
            state.setEnding("全灭结局：宿舍内再无生还者，故事在此终结。");
            state.setNarrative("最后的灯光熄灭了。没有人等到救援。");
            result.addLog("全员死亡，游戏结束。");
        }
    }

    public int getDailyFoodNeed(GameState state) {
        return (int) state.getSurvivors().stream()
                .filter(Survivor::isAlive)
                .filter(Survivor::isInDorm)
                .count();
    }

    public int getDailyWaterNeed(GameState state) {
        return getDailyFoodNeed(state);
    }

    public List<String> getResourceWarnings(GameState state) {
        ResourceStock stock = state.getResources();
        List<String> warnings = new ArrayList<>();
        long alive = state.getSurvivors().stream()
                .filter(Survivor::isAlive)
                .filter(Survivor::isInDorm)
                .count();

        if (alive > 0 && stock.getFood() < alive) {
            warnings.add(String.format(
                    "食物只够 %d 人吃，宿舍内有 %d 人需要口粮——你必须做出选择", stock.getFood(), alive));
        }
        if (alive > 0 && stock.getWater() < alive) {
            warnings.add(String.format(
                    "饮用水只够 %d 人喝，宿舍内有 %d 人需要口粮——你必须做出选择", stock.getWater(), alive));
        }
        if (stock.getFood() <= 2) {
            warnings.add("食物储备告急！");
        }
        if (stock.getWater() <= 2) {
            warnings.add("饮用水储备告急！");
        }
        return warnings;
    }
}
