package ru.shtvcamp.summer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.shtvcamp.summer.dto.AssignSquadRequest;
import ru.shtvcamp.summer.dto.ExtendPlayerExpirationRequest;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.entity.Player;
import ru.shtvcamp.summer.exception.NotFoundException;
import ru.shtvcamp.summer.mapper.PlayerMapper;
import ru.shtvcamp.summer.repository.PlayerRepository;
import ru.shtvcamp.summer.service.impl.DefaultPlayerService;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Spy
    private PlayerMapper playerMapper = Mappers.getMapper(PlayerMapper.class);

    @InjectMocks
    private DefaultPlayerService playerService;

    private Integer id;
    private Integer notExistsId;
    private String name;
    private Integer squad;
    private LocalDateTime expirationDate;

    private Player player;
    private PlayerDto playerDto;
    private AssignSquadRequest assignSquadRequest;
    private ExtendPlayerExpirationRequest extendExpirationRequest;

    @BeforeEach
    void setUp() {
        this.id = 1;
        this.notExistsId = 999_999;
        this.name = "Иван Иванов";
        this.squad = 1;
        this.expirationDate = LocalDateTime.now().plusDays(30);

        this.player = new Player();
        this.player.setId(id);
        this.player.setName(name);
        this.player.setSquad(squad);
        this.player.setExpirationDate(expirationDate);

        this.playerDto = new PlayerDto();
        this.playerDto.setId(id);
        this.playerDto.setName(name);
        this.playerDto.setSquad(squad);
        this.playerDto.setExpirationDate(expirationDate);

        this.assignSquadRequest = new AssignSquadRequest();
        this.assignSquadRequest.setUserId(id);
        this.assignSquadRequest.setSquad(2);

        this.extendExpirationRequest = new ExtendPlayerExpirationRequest();
        this.extendExpirationRequest.setUserId(id);
        this.extendExpirationRequest.setNewExpirationDate(expirationDate.plusDays(15));
    }

    @Test
    void getById_whenPlayerExists_ShouldReturnPlayerDto() {
        // Arrange
        when(this.playerRepository.findById(id)).thenReturn(Mono.just(player));

        // Act & Assert
        StepVerifier.create(this.playerService.getById(id))
                .expectNextMatches(foundPlayer -> {
                    assertEquals(id, foundPlayer.getId());
                    assertEquals(name, foundPlayer.getName());
                    assertEquals(squad, foundPlayer.getSquad());
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void getById_whenPlayerDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        when(this.playerRepository.findById(notExistsId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(this.playerService.getById(notExistsId))
                .expectErrorMatches(throwable -> throwable instanceof NotFoundException &&
                        throwable.getMessage().equals("Пользователь с id " + notExistsId + " не найден"))
                .verify();
    }

    @Test
    void getAll_whenPlayersExist_ShouldReturnPlayerDtosFlux() {
        // Arrange
        when(this.playerRepository.findAll()).thenReturn(Flux.just(player, new Player()));

        // Act & Assert
        StepVerifier.create(this.playerService.getAll())
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void getAll_whenPlayersDoNotExist_ShouldReturnEmptyFlux() {
        // Arrange
        when(this.playerRepository.findAll()).thenReturn(Flux.empty());

        // Act & Assert
        StepVerifier.create(this.playerService.getAll())
                .verifyComplete();
    }

    @Test
    void create_whenValidDataProvided_ShouldReturnCreatedPlayerDto() {
        // Arrange
        when(this.playerRepository.save(any(Player.class))).thenReturn(Mono.just(player));

        // Act & Assert
        StepVerifier.create(this.playerService.create(playerDto))
                .expectNextMatches(createdPlayer -> {
                    assertEquals(id, createdPlayer.getId());
                    assertEquals(name, createdPlayer.getName());
                    return true;
                })
                .verifyComplete();

        verify(this.playerRepository).save(any(Player.class));
    }

    @Test
    void delete_whenPlayerExists_ShouldDeletePlayer() {
        // Arrange
        when(this.playerRepository.findById(id)).thenReturn(Mono.just(player));
        when(this.playerRepository.delete(player)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(this.playerService.delete(id))
                .verifyComplete();

        verify(this.playerRepository).delete(player);
    }

    @Test
    void delete_whenPlayerDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        when(this.playerRepository.findById(notExistsId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(this.playerService.delete(notExistsId))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void getByName_whenPlayerExists_ShouldReturnPlayerDto() {
        // Arrange
        when(this.playerRepository.findByName(name)).thenReturn(Mono.just(player));

        // Act & Assert
        StepVerifier.create(this.playerService.getByName(name))
                .expectNextMatches(foundPlayer -> {
                    assertEquals(name, foundPlayer.getName());
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void assignSquad_whenPlayerExists_ShouldUpdateSquad() {
        // Arrange
        when(this.playerRepository.findById(id)).thenReturn(Mono.just(player));
        when(this.playerRepository.save(any(Player.class))).thenReturn(Mono.just(player));

        // Act & Assert
        StepVerifier.create(this.playerService.assignSquad(assignSquadRequest))
                .verifyComplete();

        assertEquals(2, player.getSquad());
        verify(this.playerRepository).save(player);
    }

    @Test
    void assignSquad_whenPlayerDoesNotExist_ShouldThrowNotFoundException() {
        // Arrange
        AssignSquadRequest badRequest = new AssignSquadRequest();
        badRequest.setUserId(notExistsId);

        when(this.playerRepository.findById(notExistsId)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(this.playerService.assignSquad(badRequest))
                .expectError(NotFoundException.class)
                .verify();
    }

    @Test
    void extendExpiration_whenPlayerExists_ShouldUpdateExpiration() {
        // Arrange
        when(this.playerRepository.findById(id)).thenReturn(Mono.just(player));
        when(this.playerRepository.save(any(Player.class))).thenReturn(Mono.just(player));

        // Act & Assert
        StepVerifier.create(this.playerService.extendExpiration(extendExpirationRequest))
                .verifyComplete();

        assertEquals(extendExpirationRequest.getNewExpirationDate(), player.getExpirationDate()); // Проверяем мутацию
        verify(this.playerRepository).save(player);
    }
}