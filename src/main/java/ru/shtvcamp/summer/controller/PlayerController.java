package ru.shtvcamp.summer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.service.PlayerService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @GetMapping
    public Mono<String> getMainPage(Model model) {
        return this.playerService.getAll()
                .collectList()
                .doOnNext(players -> {
                    Map<Integer, List<PlayerDto>> playersMap = players.stream()
                            .filter(player -> player.getSquad() != null)
                            .collect(Collectors.groupingBy(PlayerDto::getSquad));

                    model.addAttribute("firstSquad", playersMap.get(1));
                    model.addAttribute("secondSquad", playersMap.get(2));
                    model.addAttribute("thirdSquad", playersMap.get(3));
                })
                .thenReturn("main");
    }
}
