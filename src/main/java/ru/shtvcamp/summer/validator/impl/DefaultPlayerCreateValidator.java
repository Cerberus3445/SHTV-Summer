package ru.shtvcamp.summer.validator.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.exception.AlreadyExistsException;
import ru.shtvcamp.summer.service.PlayerService;
import ru.shtvcamp.summer.validator.PlayerCreateValidator;

@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultPlayerCreateValidator implements PlayerCreateValidator {

    private final PlayerService playerService;

    @Override
    public Mono<Void> validate(String name) {
        log.info("create validation {}", name);

        return this.playerService.getByName(name)
                .flatMap(user -> Mono.error( //Если пользователь найден, то flatMap выполнится
                        new AlreadyExistsException("Пользователь с именем %s уже существует".formatted(name))
                ))
                .then();
    }
}
