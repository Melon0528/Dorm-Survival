package com.zombiedorm.controller;

import com.zombiedorm.dto.GameStateDto;
import com.zombiedorm.dto.PageSubmitDto;
import com.zombiedorm.dto.SurvivorDto;
import com.zombiedorm.model.Survivor;
import com.zombiedorm.service.ExplorationService;
import com.zombiedorm.service.GameService;
import com.zombiedorm.service.ResourceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;
    private final ResourceService resourceService;
    private final ExplorationService explorationService;

    public GameController(GameService gameService, ResourceService resourceService,
                          ExplorationService explorationService) {
        this.gameService = gameService;
        this.resourceService = resourceService;
        this.explorationService = explorationService;
    }

    @PostMapping("/new")
    public GameStateDto newGame() {
        return toDto(gameService.createGame());
    }

    @GetMapping("/{gameId}")
    public GameStateDto getGame(@PathVariable String gameId) {
        return handle(() -> toDto(gameService.getGame(gameId)));
    }

    @PostMapping("/{gameId}/page/next")
    public GameStateDto nextPage(@PathVariable String gameId,
                                 @RequestBody(required = false) PageSubmitDto submit) {
        return handle(() -> toDto(gameService.nextPage(gameId, submit)));
    }

    @PostMapping("/{gameId}/page/prev")
    public GameStateDto previousPage(@PathVariable String gameId) {
        return handle(() -> toDto(gameService.previousPage(gameId)));
    }

    /** @deprecated use /page/next */
    @PostMapping("/{gameId}/advance")
    public GameStateDto advancePhase(@PathVariable String gameId,
                                     @RequestBody(required = false) PageSubmitDto submit) {
        return nextPage(gameId, submit);
    }

    @GetMapping("/{gameId}/survivors")
    public List<SurvivorDto> getSurvivors(@PathVariable String gameId) {
        return handle(() -> gameService.getGame(gameId).getSurvivors().stream()
                .map(SurvivorDto::from)
                .toList());
    }

    @GetMapping("/{gameId}/survivors/{survivorId}")
    public SurvivorDto getSurvivor(@PathVariable String gameId, @PathVariable String survivorId) {
        return handle(() -> SurvivorDto.from(gameService.getSurvivor(gameId, survivorId)));
    }

    @PostMapping("/{gameId}/recruits/{recruitId}/accept")
    public GameStateDto acceptRecruit(@PathVariable String gameId, @PathVariable String recruitId) {
        return handle(() -> toDto(gameService.acceptRecruit(gameId, recruitId)));
    }

    @PostMapping("/{gameId}/recruits/{recruitId}/reject")
    public GameStateDto rejectRecruit(@PathVariable String gameId, @PathVariable String recruitId) {
        return handle(() -> toDto(gameService.rejectRecruit(gameId, recruitId)));
    }

    @GetMapping("/roles")
    public List<Map<String, String>> getRoles() {
        return List.of(
                Map.of("role", "PROGRAMMER", "name", "程序员", "trait", "智力高，可修复设备，破解电子门锁"),
                Map.of("role", "ATHLETE", "name", "体育生", "trait", "体力高，战斗能力强"),
                Map.of("role", "SCHOLAR", "name", "学霸", "trait", "研究病毒，制作药品"),
                Map.of("role", "SOCIALITE", "name", "社牛", "trait", "招募幸存者成功率高，谈判能力强")
        );
    }

    private GameStateDto toDto(com.zombiedorm.model.GameState state) {
        return GameStateDto.from(state, resourceService, explorationService);
    }

    private <T> T handle(GameSupplier<T> supplier) {
        try {
            return supplier.get();
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("游戏不存在")) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @FunctionalInterface
    private interface GameSupplier<T> {
        T get();
    }
}
