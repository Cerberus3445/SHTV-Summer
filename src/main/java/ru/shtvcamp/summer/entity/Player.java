package ru.shtvcamp.summer.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Getter
@Setter
@Table(schema = "player", value = "players")
@AllArgsConstructor
@NoArgsConstructor
public class Player {

    @Id
    private Integer id;

    private String name;

    private Integer squad;

    private LocalDateTime expirationDate;

    private byte[] image;
}
