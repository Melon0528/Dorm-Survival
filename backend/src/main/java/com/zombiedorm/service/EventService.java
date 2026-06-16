package com.zombiedorm.service;

import com.zombiedorm.model.DormEvent;
import com.zombiedorm.model.GameState;
import com.zombiedorm.model.ResourceStock;
import com.zombiedorm.model.Survivor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class EventService {

    private final Random random = new Random();

    public DormEvent generateEvent(GameState state) {
        if (hasSocialiteInDorm(state) && state.getDay() % 5 == 0) {
            return new DormEvent(
                    "socialite_broadcast",
                    "社牛广播招人",
                    "社牛把宿舍里的小音箱接到走廊广播线上，向还躲在附近的学生喊话。清理过的房间越多，越有底气收留新人。",
                    List.of("广播招人（生成待收留候选人）", "保持安静（避免吸引丧尸）")
            );
        }
        if (state.getUnlockedDormRooms() < GameState.ROOMS_PER_FLOOR && state.getDay() % 4 == 0) {
            return new DormEvent(
                    "floor_gate_hint",
                    "楼梯间的大门",
                    "你们发现这一层楼梯间之间都有厚重的大门。只要一间一间清理完本层宿舍，就能隔绝丧尸、解锁更多床位。",
                    List.of("记录清理路线（明天可继续派人清理宿舍）")
            );
        }
        return switch (state.getDay() % 5) {
            case 1 -> new DormEvent(
                    "distress_signal",
                    "发现求救信号",
                    "收音机里传来断断续续的呼救声，似乎来自体育馆方向。",
                    List.of("前往救援（消耗1食物，可能获得幸存者线索）", "忽略（保存物资）")
            );
            case 2 -> new DormEvent(
                    "stranger_knock",
                    "陌生幸存者敲门",
                    "深夜，有人拍打防盗门求收留。透过猫眼，你看到一名瑟瑟发抖的学生。",
                    List.of("让TA先在楼道等候（加入待收留列表）", "拒绝（无事发生，但士气下降）")
            );
            case 3 -> new DormEvent(
                    "hallway_survivors",
                    "走廊里的低语",
                    "门外传来几个人压低声音讨论物资的动静。他们看起来还保持理智，但你们没有足够床位时会很难安置他们。",
                    List.of("隔门交涉（可能出现待收留幸存者）", "不要出声")
            );
            case 4 -> new DormEvent(
                    "power_outage",
                    "宿舍停电",
                    "整栋楼突然断电，黑暗中有东西在走廊游荡。",
                    List.of("使用备用电池（消耗1电池，全员安全）", "放弃照明（全员健康-5）")
            );
            default -> new DormEvent(
                    "military_broadcast",
                    "军方广播",
                    "电台恢复信号：军方救援队正在向校园推进，预计第30天抵达。",
                    List.of("记录坐标（获得希望，无消耗）")
            );
        };
    }

    public DormEvent generateEvent(int day) {
        GameState state = new GameState();
        state.setDay(day);
        return generateEvent(state);
    }

    public List<String> applyChoice(GameState state, int choiceIndex) {
        DormEvent event = state.getCurrentEvent();
        if (event == null) {
            throw new IllegalArgumentException("今日没有待处理事件");
        }
        if (choiceIndex < 0 || choiceIndex >= event.getChoices().size()) {
            throw new IllegalArgumentException("无效的事件选项");
        }

        List<String> logs = new ArrayList<>();
        ResourceStock stock = state.getResources();
        String choice = event.getChoices().get(choiceIndex);
        logs.add("事件「" + event.getTitle() + "」：选择了「" + choice + "」");

        switch (event.getId()) {
            case "distress_signal" -> {
                if (choiceIndex == 0) {
                    if (stock.getFood() > 0) stock.setFood(stock.getFood() - 1);
                    logs.add("你们消耗食物前往救援，发现是陷阱，但获得了体育馆情报。");
                } else {
                    logs.add("你们选择保存物资，心中却有一丝不安。");
                }
            }
            case "stranger_knock" -> {
                if (choiceIndex == 0) {
                    addRecruit(state, logs, "敲门求助");
                } else {
                    for (Survivor s : state.getSurvivors()) {
                        if (s.isAlive() && s.isInDorm()) s.setHealth(Math.max(0, s.getHealth() - 3));
                    }
                    logs.add("你们拒绝了敲门者。门外的人最终离开，宿舍气氛压抑。");
                }
            }
            case "hallway_survivors" -> {
                if (choiceIndex == 0 && random.nextInt(100) < 70) {
                    addRecruit(state, logs, "走廊交涉");
                } else if (choiceIndex == 0) {
                    logs.add("对方听见里面人多，很快转身离开，没有留下身份。");
                } else {
                    logs.add("你们保持沉默，门外的低语逐渐远去。");
                }
            }
            case "socialite_broadcast" -> {
                if (choiceIndex == 0) {
                    addRecruit(state, logs, "社牛广播");
                    if (random.nextInt(100) < 45) {
                        addRecruit(state, logs, "社牛广播");
                    }
                } else {
                    logs.add("你们选择保持安静，避免广播声引来丧尸。");
                }
            }
            case "floor_gate_hint" -> logs.add("你们确认了楼层结构：楼梯间有大门，逐间清理宿舍能扩大安全区。");
            case "power_outage" -> {
                if (choiceIndex == 0) {
                    if (stock.getBattery() > 0) {
                        stock.setBattery(stock.getBattery() - 1);
                        logs.add("电池维持了照明，夜袭被成功抵御。");
                    } else {
                        logs.add("电池不足！只能在黑暗中硬撑。");
                        applyAllDamage(state, 8);
                    }
                } else {
                    applyAllDamage(state, 5);
                    logs.add("你们在黑暗中度过可怕的一夜。");
                }
            }
            case "military_broadcast" -> logs.add("救援进度已确认：坚持到第30天！");
        }

        state.setEventResolved(true);
        return logs;
    }

    private void addRecruit(GameState state, List<String> logs, String source) {
        if (state.getDormCapacity() <= state.getDormOccupancy()) {
            logs.add("有人愿意加入，但宿舍床位已满。先清理更多房间，才能真正收留新人。");
        }
        state.getPendingRecruits().add(com.zombiedorm.model.PendingRecruit.create(source));
        logs.add("一名幸存者进入待收留列表。请回主界面的“收留幸存者”面板查看属性并决定去留。");
    }

    private boolean hasSocialiteInDorm(GameState state) {
        return state.getSurvivors() != null && state.getSurvivors().stream()
                .anyMatch(s -> s.isAlive() && s.isInDorm() && s.getRole() == com.zombiedorm.model.CharacterRole.SOCIALITE);
    }

    private void applyAllDamage(GameState state, int damage) {
        for (Survivor s : state.getSurvivors()) {
            if (s.isAlive() && s.isInDorm()) {
                s.setHealth(Math.max(0, s.getHealth() - damage));
                if (s.getHealth() <= 0) {
                    s.setAlive(false);
                    s.setStatusMessage("在事件中不幸死亡");
                }
            }
        }
    }
}
