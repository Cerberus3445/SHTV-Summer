package ru.shtvcamp.summer.mapper;

import org.mapstruct.Mapper;
import ru.shtvcamp.summer.dto.PlayerDto;
import ru.shtvcamp.summer.entity.Player;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    PlayerDto toDto(Player entity);

    Player toEntity(PlayerDto dto);

    List<PlayerDto> toDto(List<Player> entities);
}
