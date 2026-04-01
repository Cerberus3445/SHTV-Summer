package ru.shtvcamp.summer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlayerDto {

    private Integer id;

    private String name;

    private Integer squad;

    private LocalDateTime expirationDate;

    private byte[] image;
}
