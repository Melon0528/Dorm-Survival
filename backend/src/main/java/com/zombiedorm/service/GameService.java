package com.zombiedorm.service;

import com.zombiedorm.dto.PageSubmitDto;
import com.zombiedorm.dto.RationRequestDto;
import com.zombiedorm.model.BookPage;
import com.zombiedorm.model.GameState;
import com.zombiedorm.model.PendingRecruit;
import com.zombiedorm.model.Survivor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class GameService {

    private final Map<String, GameState> games = new ConcurrentHashMap<>();
    private final ResourceService resourceService;
    private final ExplorationService explorationService;
    private final EventService eventService;

    public GameService(ResourceService resourceService, ExplorationService explorationService,
                       EventService eventService) {
        this.resourceService = resourceService;
        this.explorationService = explorationService;
        this.eventService = eventService;
    }

    public GameState createGame() {
        GameState state = GameState.newGame();
        games.put(state.getGameId(), state);
        return state;
    }

    public GameState getGame(String gameId) {
        GameState state = games.get(gameId);
        if (state == null) {
            throw new IllegalArgumentException("游戏不存在: " + gameId);
        }
        if (state.getBookPage() == BookPage.EVENT && state.getCurrentEvent() == null) {
            state.setCurrentEvent(eventService.generateEvent(state));
        }
        return state;
    }

    public GameState nextPage(String gameId, PageSubmitDto submit) {
        GameState state = getGame(gameId);
        if (state.isGameOver()) {
            return state;
        }

        BookPage current = state.getBookPage();

        switch (current) {
            case SETTLEMENT -> {
                state.setBookPage(BookPage.RATION);
                state.setNarrative("第 " + state.getDay() + " 天 · 第2页：查看全员状态，分配口粮。");
            }
            case RATION -> {
                if (submit == null || submit.getRation() == null) {
                    throw new IllegalArgumentException("请先完成食物和饮用水的分配");
                }
                List<String> treatmentLogs = resourceService.validateAndSaveRation(state, submit.getRation());
                state.setTreatmentLogs(treatmentLogs);
                state.setBookPage(BookPage.EXPLORATION);
                state.setNarrative("第 " + state.getDay() + " 天 · 第3页：选择探索者与目的地。");
            }
            case EXPLORATION -> {
                if (submit == null || submit.getExploration() == null) {
                    if (state.getActiveExpeditions().size() >= state.getUnlockedDormRooms()) {
                        state.setExplorationLogs(List.of("所有可用外出名额都已派出，今天无法再派人行动。"));
                    } else {
                        state.setExplorationLogs(List.of("今天没有安排新的外出行动。"));
                    }
                } else {
                    List<String> exploreLogs = explorationService.startExpedition(state, submit.getExploration());
                    state.setExplorationLogs(exploreLogs);
                }
                state.setCurrentEvent(eventService.generateEvent(state));
                state.setEventResolved(false);
                state.setBookPage(BookPage.EVENT);
                state.setNarrative("第 " + state.getDay() + " 天 · 第4页：处理宿舍突发事件。");
            }
            case EVENT -> endDay(state, submit);
        }

        return state;
    }

    public GameState previousPage(String gameId) {
        GameState state = getGame(gameId);
        if (state.isGameOver() || state.getBookPage() == BookPage.SETTLEMENT) {
            return state;
        }
        state.setBookPage(state.getBookPage().previous());
        state.setNarrative("翻回 · " + state.getBookPage().getDisplayName());
        return state;
    }

    private void endDay(GameState state, PageSubmitDto submit) {
        if (submit == null || submit.getEventChoiceIndex() == null) {
            throw new IllegalArgumentException("请先处理宿舍事件并做出选择");
        }
        if (state.isEventResolved()) {
            throw new IllegalArgumentException("今日事件已处理");
        }

        Set<String> aliveBefore = state.getSurvivors().stream()
                .filter(Survivor::isAlive)
                .map(Survivor::getId)
                .collect(Collectors.toSet());

        List<String> eventLogs = eventService.applyChoice(state, submit.getEventChoiceIndex());
        state.setEventLogs(eventLogs);

        SettlementResult settlement = resourceService.settleNight(state);
        List<String> expeditionLogs = explorationService.processExpeditionDayEnd(state);
        List<String> allLogs = new ArrayList<>();
        if (!state.getTreatmentLogs().isEmpty()) {
            allLogs.add("--- 今日用药 ---");
            allLogs.addAll(state.getTreatmentLogs());
        }
        if (!state.getExplorationLogs().isEmpty()) {
            allLogs.add("--- 今日探索 ---");
            allLogs.addAll(state.getExplorationLogs());
        }
        if (!expeditionLogs.isEmpty()) {
            allLogs.add("--- 远征进度 ---");
            allLogs.addAll(expeditionLogs);
        }
        if (!eventLogs.isEmpty()) {
            allLogs.add("--- 宿舍事件 ---");
            allLogs.addAll(eventLogs);
        }
        allLogs.add("--- 夜晚结算 ---");
        allLogs.addAll(settlement.getLogs());
        List<String> deathLogs = state.getSurvivors().stream()
                .filter(s -> aliveBefore.contains(s.getId()))
                .filter(s -> !s.isAlive())
                .map(s -> s.getName() + " 已死亡：" + s.getStatusMessage())
                .toList();
        if (!deathLogs.isEmpty()) {
            allLogs.add("--- 死亡记录 ---");
            allLogs.addAll(deathLogs);
        }
        state.setSettlementLogs(allLogs);

        if (state.getDay() >= state.getMaxDays() && !state.isGameOver()) {
            state.setGameOver(true);
            state.setEnding("救援结局：你们坚持到了第30天，军方救援队抵达校园！");
            state.setNarrative("远处传来直升机的轰鸣声，你们终于等到了救援。");
            return;
        }

        long alive = state.getSurvivors().stream().filter(Survivor::isAlive).count();
        if (alive == 0) {
            state.setGameOver(true);
            state.setEnding("全灭结局：宿舍内再无生还者，故事在此终结。");
            state.setNarrative("最后的灯光熄灭了。没有人等到救援。");
            return;
        }

        state.setDay(state.getDay() + 1);
        state.clearDailyPlans();
        state.setBookPage(BookPage.SETTLEMENT);
        state.setNarrative("第 " + state.getDay() + " 天 · 翻开新的一页，先回顾昨夜结算。");
    }

    public Survivor getSurvivor(String gameId, String survivorId) {
        return getGame(gameId).getSurvivors().stream()
                .filter(s -> s.getId().equals(survivorId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("成员不存在: " + survivorId));
    }

    public GameState acceptRecruit(String gameId, String recruitId) {
        GameState state = getGame(gameId);
        if (state.getDormOccupancy() >= state.getDormCapacity()) {
            throw new IllegalArgumentException("宿舍床位已满，请先清理并解锁新的宿舍房间");
        }

        PendingRecruit recruit = state.getPendingRecruits().stream()
                .filter(r -> r.getId().equals(recruitId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("待收留幸存者不存在"));
        Survivor survivor = recruit.getSurvivor();
        survivor.setInDorm(true);
        survivor.setStatusMessage("被收留进宿舍，正在适应新的队伍");
        state.getSurvivors().add(survivor);
        state.getPendingRecruits().remove(recruit);
        state.setNarrative("你们收留了 " + survivor.getName() + "，宿舍里多了一份希望，也多了一张要分配的嘴。");
        return state;
    }

    public GameState rejectRecruit(String gameId, String recruitId) {
        GameState state = getGame(gameId);
        PendingRecruit recruit = state.getPendingRecruits().stream()
                .filter(r -> r.getId().equals(recruitId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("待收留幸存者不存在"));
        state.getPendingRecruits().remove(recruit);
        state.setNarrative("你们拒绝了 " + recruit.getSurvivor().getName() + "，走廊里很快只剩下脚步声。");
        return state;
    }
}
