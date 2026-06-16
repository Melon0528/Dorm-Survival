package com.zombiedorm.service;

import com.zombiedorm.dto.PageSubmitDto;
import com.zombiedorm.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class ExplorationService {

    private final Random random = new Random();

    public List<String> startExpedition(GameState state, PageSubmitDto.ExplorationRequestDto request) {
        List<String> logs = new ArrayList<>();
        if (state.getActiveExpeditions().size() >= state.getUnlockedDormRooms()) {
            throw new IllegalArgumentException("当前可同时派遣 " + state.getUnlockedDormRooms() + " 人，请等待外出成员返回或解锁更多宿舍");
        }

        Survivor survivor = state.getSurvivors().stream()
                .filter(s -> s.getId().equals(request.getSurvivorId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("探索队员不存在"));

        if (!survivor.isAlive()) {
            throw new IllegalArgumentException("无法派遣已死亡的成员");
        }
        if (!survivor.isInDorm()) {
            throw new IllegalArgumentException("该成员已经外出，尚未返回宿舍");
        }

        if (Expedition.ACTION_DORM_CLEARING.equals(request.getActionType())) {
            return startDormClearing(state, survivor);
        }

        CampusLocation location;
        try {
            location = CampusLocation.valueOf(request.getLocation());
        } catch (Exception e) {
            throw new IllegalArgumentException("无效的探索地点");
        }

        if (location == CampusLocation.DORM) {
            throw new IllegalArgumentException("宿舍楼无需探索，请选择校园其他建筑");
        }

        ResourceStock stock = state.getResources();
        for (String item : request.getCarriedItems()) {
            deductItem(stock, item);
            logs.add(survivor.getName() + " 携带了 " + itemLabel(item) + "。");
        }

        int days = location.getSearchDays();
        Expedition expedition = new Expedition();
        expedition.setSurvivorId(survivor.getId());
        expedition.setSurvivorName(survivor.getName());
        expedition.setRole(survivor.getRole());
        expedition.setActionType(Expedition.ACTION_CAMPUS_SEARCH);
        expedition.setLocation(location);
        expedition.setDaysRemaining(days);
        expedition.setTotalDays(days);
        expedition.setCarriedItems(new ArrayList<>(request.getCarriedItems()));
        state.getActiveExpeditions().add(expedition);

        survivor.setInDorm(false);
        survivor.setStatusMessage("外出搜刮中，预计 " + days + " 天后返回");
        logs.add(String.format("%s 前往 %s 搜刮，预计 %d 天后返回。搜刮结果将在返回后的结算页显示。",
                survivor.getName(), location.getDisplayName(), days));
        return logs;
    }

    private List<String> startDormClearing(GameState state, Survivor survivor) {
        List<String> logs = new ArrayList<>();
        DormRoomProgress room = state.getNextLockedRoom();
        if (room == null) {
            throw new IllegalArgumentException("这一层宿舍已经全部清理完毕，暂时没有新的房间可解锁");
        }
        boolean alreadyClearingRoom = state.getActiveExpeditions().stream()
                .anyMatch(e -> Expedition.ACTION_DORM_CLEARING.equals(e.getActionType()));
        if (alreadyClearingRoom) {
            throw new IllegalArgumentException("宿舍房间需要一间一间排查，当前已有成员在清理房间");
        }

        Expedition expedition = new Expedition();
        expedition.setSurvivorId(survivor.getId());
        expedition.setSurvivorName(survivor.getName());
        expedition.setRole(survivor.getRole());
        expedition.setActionType(Expedition.ACTION_DORM_CLEARING);
        expedition.setClearingRoomNumber(room.getRoomNumber());
        expedition.setDaysRemaining(1);
        expedition.setTotalDays(1);
        state.getActiveExpeditions().add(expedition);

        survivor.setInDorm(false);
        survivor.setStatusMessage("正在清理 " + room.getRoomLabel() + " 宿舍，今晚回报进度");
        logs.add(String.format("%s 前往清理 %s 宿舍。楼梯间的大门暂时挡住了更多丧尸，清完这一层房间后才能安全收留更多幸存者。",
                survivor.getName(), room.getRoomLabel()));
        return logs;
    }

    public List<String> processExpeditionDayEnd(GameState state) {
        List<String> logs = new ArrayList<>();
        List<Expedition> expeditions = new ArrayList<>(state.getActiveExpeditions());
        if (expeditions.isEmpty()) {
            return logs;
        }

        List<Expedition> remaining = new ArrayList<>();
        for (Expedition expedition : expeditions) {
            expedition.setDaysRemaining(expedition.getDaysRemaining() - 1);
            processExpedition(state, expedition, remaining, logs);
        }
        state.setActiveExpeditions(remaining);
        return logs;
    }

    private void processExpedition(GameState state, Expedition expedition, List<Expedition> remaining, List<String> logs) {
        Survivor survivor = state.getSurvivors().stream()
                .filter(s -> s.getId().equals(expedition.getSurvivorId()))
                .findFirst()
                .orElse(null);

        if (survivor == null || !survivor.isAlive()) {
            logs.add("外出搜刮者没有回来，远征记录中断。");
            return;
        }

        if (expedition.getDaysRemaining() > 0) {
            survivor.setStatusMessage("仍在 " + expedition.getLocation().getDisplayName()
                    + " 搜刮，预计 " + expedition.getDaysRemaining() + " 天后返回");
            logs.add(survivor.getName() + " 仍未返回宿舍，还需要 "
                    + expedition.getDaysRemaining() + " 天。");
            remaining.add(expedition);
            return;
        }

        if (Expedition.ACTION_DORM_CLEARING.equals(expedition.getActionType())) {
            processDormClearing(state, expedition, survivor, logs);
            return;
        }

        CampusLocation location = expedition.getLocation();
        ResourceStock stock = state.getResources();
        List<String> carriedItems = expedition.getCarriedItems();
        int combatBonus = carriedItems.contains("toolbox") ? 15 : 0;
        int intelBonus = carriedItems.contains("battery") ? 10 : 0;
        int successScore = survivor.getEffectiveStamina() + survivor.getEffectiveCombat()
                + combatBonus + intelBonus - location.getDanger() * 12;

        survivor.setInDorm(true);
        if (successScore >= 40) {
            int food = location.getFoodLoot() + random.nextInt(2);
            int water = location.getWaterLoot() + random.nextInt(2);
            int medicine = location == CampusLocation.INFIRMARY ? 1 + random.nextInt(2) : 0;
            stock.setFood(stock.getFood() + food);
            stock.setWater(stock.getWater() + water);
            if (medicine > 0) {
                stock.setMedicine(stock.getMedicine() + medicine);
            }
            logs.add(String.format("%s 成功探索 %s，带回 食物+%d 水+%d%s。",
                    survivor.getName(), location.getDisplayName(), food, water,
                    medicine > 0 ? " 药品+" + medicine : ""));
            survivor.setStatusMessage("探索归来，收获颇丰");
        } else if (successScore >= 20) {
            int food = Math.max(0, location.getFoodLoot() - 1);
            stock.setFood(stock.getFood() + food);
            logs.add(survivor.getName() + " 在 " + location.getDisplayName() + " 勉强搜到 食物+" + food + "，但受了轻伤。");
            survivor.setHealth(Math.max(0, survivor.getHealth() - 10));
            survivor.setStatusMessage("探索归来，受了轻伤");
        } else {
            logs.add(survivor.getName() + " 在 " + location.getDisplayName() + " 遭遇丧尸，狼狈逃回！");
            survivor.setHealth(Math.max(0, survivor.getHealth() - 20));
            survivor.setStatusMessage("探索失败，惊险逃脱");
            if (survivor.getHealth() <= 0) {
                survivor.setAlive(false);
                survivor.setStatusMessage("探索中不幸遇难");
                logs.add(survivor.getName() + " 未能活着回到宿舍……");
            }
        }

        if (random.nextInt(100) < location.getDanger() * 8 && survivor.isAlive()) {
            if (survivor.getInfectionStage() == InfectionStage.NONE) {
                survivor.setInfectionStage(InfectionStage.INCUBATION);
                logs.add("警告：" + survivor.getName() + " 可能已被感染（潜伏期）。");
            }
        }
    }

    private void processDormClearing(GameState state, Expedition expedition, Survivor survivor, List<String> logs) {
        survivor.setInDorm(true);
        DormRoomProgress room = state.getFloorRooms().stream()
                .filter(r -> r.getRoomNumber() == expedition.getClearingRoomNumber())
                .findFirst()
                .orElse(null);
        if (room == null) {
            survivor.setStatusMessage("清理归来，但目标房间记录丢失");
            logs.add(survivor.getName() + " 清理归来，但目标房间记录丢失。");
            return;
        }

        int before = room.getClearingProgress();
        int progress = Math.min(100, 50 + survivor.getEffectiveCombat() / 5 + random.nextInt(11));
        room.addProgress(progress);
        logs.add(String.format("%s 清理了 %s 宿舍，进度 %d%% → %d%%。",
                survivor.getName(), room.getRoomLabel(), before, room.getClearingProgress()));

        if (random.nextInt(100) < 18) {
            survivor.setHealth(Math.max(0, survivor.getHealth() - 8));
            logs.add(survivor.getName() + " 在排查床底和柜子时受了轻伤，生命 -8。");
            if (survivor.getHealth() <= 0) {
                survivor.setAlive(false);
                survivor.setStatusMessage("清理宿舍时不幸遇难");
                logs.add(survivor.getName() + " 没能活着回来。");
                return;
            }
        }

        if (room.isUnlocked()) {
            survivor.setStatusMessage("完成宿舍清理，解锁了新的床位");
            logs.add(room.getRoomLabel() + " 宿舍已经清理完毕，可多收留 4 名幸存者。");
        } else {
            survivor.setStatusMessage("清理归来，房间仍需继续排查");
            logs.add(room.getRoomLabel() + " 宿舍还没有完全安全，需要继续清理。");
        }
    }

    private void deductItem(ResourceStock stock, String item) {
        switch (item) {
            case "battery" -> {
                if (stock.getBattery() <= 0) throw new IllegalArgumentException("电池不足");
                stock.setBattery(stock.getBattery() - 1);
            }
            case "toolbox" -> {
                if (stock.getToolbox() <= 0) throw new IllegalArgumentException("工具箱不足");
                stock.setToolbox(stock.getToolbox() - 1);
            }
            case "medicine" -> {
                if (stock.getMedicine() <= 0) throw new IllegalArgumentException("药品不足");
                stock.setMedicine(stock.getMedicine() - 1);
            }
            case "bandage" -> {
                if (stock.getBandage() <= 0) throw new IllegalArgumentException("绷带不足");
                stock.setBandage(stock.getBandage() - 1);
            }
            default -> throw new IllegalArgumentException("无法携带该道具: " + item);
        }
    }

    private String itemLabel(String item) {
        return switch (item) {
            case "battery" -> "电池";
            case "toolbox" -> "工具箱";
            case "medicine" -> "药品";
            case "bandage" -> "绷带";
            default -> item;
        };
    }

    public List<MapLocationDto> listLocations() {
        List<MapLocationDto> list = new ArrayList<>();
        for (CampusLocation loc : CampusLocation.values()) {
            if (loc == CampusLocation.DORM) continue;
            list.add(new MapLocationDto(loc.name(), loc.getDisplayName(), loc.getTrait(), loc.getDanger(),
                    loc.getSearchDays()));
        }
        return list;
    }

    public record MapLocationDto(String id, String name, String trait, int danger, int searchDays) {}
}
