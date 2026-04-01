package ru.shtvcamp.summer.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.exception.NotFoundException;
import ru.shtvcamp.summer.dto.AssignSquadRequest;
import ru.shtvcamp.summer.dto.ExtendPlayerExpirationRequest;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.mapper.PlayerMapper;
import ru.shtvcamp.summer.repository.PlayerRepository;
import ru.shtvcamp.summer.service.PlayerService;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class DefaultPlayerService implements PlayerService {

    private final PlayerRepository playerRepository;

    private final PlayerMapper playerMapper;

    @Override
    @Cacheable(value = "player", key = "#id")
    public Mono<PlayerDto> getById(Integer id) {
        log.info("getById {}", id);

        return this.playerRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("Пользователь с id %d не найден".formatted(id)
                )))
                .map(this.playerMapper::toDto);
    }

    @Override
    @Cacheable("players")
    public Flux<PlayerDto> getAll() {
        log.info("getAll");

        return this.playerRepository.findAll()
                .map(this.playerMapper::toDto);
    }

    @Override
    @Transactional
    @CacheEvict(value = "players", allEntries = true)
    public Mono<PlayerDto> create(PlayerDto dto) {
        log.info("create {}", dto);

        return Mono.just(dto)
                .map(this.playerMapper::toEntity)
                .flatMap(this.playerRepository::save)
                .map(this.playerMapper::toDto);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "players", allEntries = true),
            @CacheEvict(value = "player", key = "#id")
    })
    public Mono<Void> delete(Integer id) {
        log.info("delete {}", id);

        return this.playerRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("Пользователь с id %d не найден".formatted(id)
                        )))
                .flatMap(this.playerRepository::delete);
    }

    @Override
    public Mono<PlayerDto> getByName(String name) {
        log.info("getByName {}", name);

        return this.playerRepository.findByName(name)
                .map(this.playerMapper::toDto);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "players", allEntries = true),
            @CacheEvict(value = "player", key = "#request.userId")
    })
    public Mono<Void> assignSquad(AssignSquadRequest request) {
        log.info("assignSquad {}", request);

        return this.playerRepository.findById(request.getUserId())
                .switchIfEmpty(Mono.error(
                        new NotFoundException("Пользователь с id %d не найден".formatted(request.getUserId())
                        )))
                .doOnNext(player -> player.setSquad(request.getSquad()))
                .flatMap(this.playerRepository::save)
                .then();
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "players", allEntries = true),
            @CacheEvict(value = "player", key = "#request.userId")
    })
    public Mono<Void> extendExpiration(ExtendPlayerExpirationRequest request) {
        log.info("extendExpiration {}", request);

        return this.playerRepository.findById(request.getUserId())
                .switchIfEmpty(Mono.error(
                        new NotFoundException("Пользователь с id %d не найден".formatted(request.getUserId())
                        )))
                .doOnNext(player -> player.setExpirationDate(request.getNewExpirationDate()))
                .flatMap(this.playerRepository::save)
                .then();
    }
}
