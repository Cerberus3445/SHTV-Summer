package ru.shtvcamp.summer.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.dto.AssignSquadRequest;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.exception.NotFoundException;
import ru.shtvcamp.summer.security.DevSecurityConfig;
import ru.shtvcamp.summer.service.PlayerService;
import ru.shtvcamp.summer.validator.PlayerCreateValidator;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("dev")
@WebFluxTest(controllers = AdminController.class)
@Import(DevSecurityConfig.class)
public class AdminControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private PlayerService playerService;

    @MockitoBean
    private PlayerCreateValidator createValidator;

    @Test
    public void getAdminPage_ShouldAddAttributesToModel() {
        // Arrange
        when(this.playerService.getAll()).thenReturn(Flux.empty());

        // Act & Assert
        this.webTestClient.get().uri("/admin")
                .exchange()
                .expectStatus().isOk();

        verify(this.playerService, times(1)).getAll();
    }

    @Test
    public void assignSquad_WhenPlayerNotFound_ShouldRedirectAndAddErrorToModel() {
        // Arrange
        when(this.playerService.assignSquad(any(AssignSquadRequest.class)))
                .thenReturn(Mono.error(new NotFoundException("Пользователь не найден")));

        // Act & Assert
        this.webTestClient.post().uri("/admin/assign-squad")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("userId", "999")
                        .with("squad", "2"))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/admin");

        verify(this.playerService).assignSquad(any());
    }

    @Test
    public void createPlayer_WhenValidData_ShouldRedirectToAdmin() {
        // Arrange
        String validName = "Иван Иванов";
        PlayerDto playerDto = new PlayerDto();
        playerDto.setName(validName);

        when(this.createValidator.validate(validName)).thenReturn(Mono.empty());
        when(this.playerService.create(any(PlayerDto.class))).thenReturn(Mono.just(playerDto));

        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        // Передаем объект как JSON часть для @RequestPart("player")
        bodyBuilder.part("player", playerDto, MediaType.APPLICATION_JSON);
        bodyBuilder.part("imageFile", new byte[]{1, 2, 3})
                .filename("avatar.png")
                .contentType(MediaType.IMAGE_PNG);

        // Act & Assert
        this.webTestClient.post().uri("/admin/create")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/admin");

        verify(this.createValidator).validate(validName);
        verify(this.playerService).create(any(PlayerDto.class));
    }

    @Test
    public void deletePlayer_WhenValidData_ShouldRedirectToAdmin() {
        // Arrange
        when(this.playerService.delete(1)).thenReturn(Mono.empty());

        // Act & Assert
        this.webTestClient.post().uri("/admin/delete")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("userId", "1"))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/admin");

        verify(this.playerService).delete(1);
    }

    @Test
    public void extendPlayerExpiration_WhenValidData_ShouldRedirectToAdmin() {
        // Arrange
        when(this.playerService.extendExpiration(any())).thenReturn(Mono.empty());

        // Act & Assert
        this.webTestClient.post().uri("/admin/extend-expiration")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("userId", "1")
                        .with("newExpirationDate", LocalDateTime.now().toString()))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().location("/admin");

        verify(this.playerService).extendExpiration(any());
    }
}