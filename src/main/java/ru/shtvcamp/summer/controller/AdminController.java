package ru.shtvcamp.summer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.dto.AssignSquadRequest;
import ru.shtvcamp.summer.dto.DeleteUserRequest;
import ru.shtvcamp.summer.dto.ExtendPlayerExpirationRequest;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.service.PlayerService;
import ru.shtvcamp.summer.validator.PlayerCreateValidator;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlayerCreateValidator createValidator;

    private final PlayerService playerService;

    @GetMapping
    public Mono<String> getAdminPage(Model model){
        return Mono.just(new PlayerDto())
                .doOnNext(player -> model.addAttribute("player", player))
                .flatMapMany(player -> this.playerService.getAll())
                .collectList()
                .doOnNext(players -> model.addAttribute("players", players))
                .map(players -> new AssignSquadRequest())
                .doOnNext(request -> model.addAttribute("assignSquadRequest", request))
                .map(players -> new ExtendPlayerExpirationRequest())
                .doOnNext(request -> model.addAttribute("extendPlayerExpirationRequest", request))
                .map(request -> new DeleteUserRequest())
                .doOnNext(request -> model.addAttribute("deleteUserRequest", request))
                .thenReturn("admin");
    }

    @PostMapping("/assign-squad")
    public Mono<String> assignSquad(@ModelAttribute("assignSquadRequest") AssignSquadRequest request,
                                    Model model){
        return this.playerService.assignSquad(request)
                .thenReturn("redirect:/admin")
                .onErrorResume( ex -> {
                    model.addAttribute("notFoundException", ex.getMessage());
                    return Mono.just("redirect:/admin");
                });
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<String> createPlayer(@RequestPart("player") PlayerDto dto,
                                     @RequestPart("imageFile") FilePart imageFile) {
        return this.createValidator.validate(dto.getName())
                .then(DataBufferUtils.join(imageFile.content()) // Реактивно собираем поток байтов
                        .map(dataBuffer -> {
                            byte[] bytes = new byte[dataBuffer.readableByteCount()];
                            dataBuffer.read(bytes);
                            DataBufferUtils.release(dataBuffer);
                            return bytes;
                        }))
                .doOnNext(dto::setImage)
                .then(this.playerService.create(dto))
                .thenReturn("redirect:/admin");
    }

    @PostMapping("/delete")
    public Mono<String> deletePlayer(@ModelAttribute("deleteUserRequest") DeleteUserRequest request){
        return this.playerService.delete(request.getUserId())
                .thenReturn("redirect:/admin")
                .onErrorResume(ex -> {
                    String encodedError = java.net.URLEncoder.encode(ex.getMessage(), java.nio.charset.StandardCharsets.UTF_8);
                    return Mono.just("redirect:/admin?error=" + encodedError);
                });
    }

    @PostMapping("/extend-expiration")
    public Mono<String> extendPlayerExpiration(@ModelAttribute("updatePlayerRequest") ExtendPlayerExpirationRequest request) {
        return this.playerService.extendExpiration(request)
                .thenReturn("redirect:/admin");
    }
}
