package ru.shtvcamp.summer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.service.PlayerService;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
public class ImageController {

    private final PlayerService playerService;

    @GetMapping("/player/{id}")
    public Mono<ResponseEntity<?>> getCategoryImage(@PathVariable Integer id) {
        return this.playerService.getById(id)
                .map(player -> ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(player.getImage()));

    }
}
