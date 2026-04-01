package ru.shtvcamp.summer.validator;

import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.dto.PlayerDto;

public interface PlayerCreateValidator {

    Mono<Void> validate(String name);
}
