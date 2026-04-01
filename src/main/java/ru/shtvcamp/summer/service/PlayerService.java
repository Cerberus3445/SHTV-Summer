package ru.shtvcamp.summer.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.dto.AssignSquadRequest;
import ru.shtvcamp.summer.dto.ExtendPlayerExpirationRequest;
import ru.shtvcamp.summer.dto.PlayerDto;

public interface PlayerService {

    Mono<PlayerDto> getById(Integer id);

    Flux<PlayerDto> getAll();

    Mono<PlayerDto> create(PlayerDto dto);

    Mono<Void> delete(Integer id);

    Mono<PlayerDto> getByName(String name);

    Mono<Void> assignSquad(AssignSquadRequest request);

    Mono<Void> extendExpiration(ExtendPlayerExpirationRequest request);
}
