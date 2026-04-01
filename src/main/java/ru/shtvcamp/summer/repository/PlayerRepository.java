package ru.shtvcamp.summer.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ru.shtvcamp.summer.entity.Player;

@Repository
public interface PlayerRepository extends ReactiveCrudRepository<Player, Integer> {

    Mono<Player> findByName(String name);

    Mono<Boolean> existsByName(String name);
}
