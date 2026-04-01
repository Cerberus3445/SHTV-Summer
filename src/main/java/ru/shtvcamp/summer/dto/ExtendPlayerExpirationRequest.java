package ru.shtvcamp.summer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtendPlayerExpirationRequest {

    private Integer userId;

    private LocalDateTime newExpirationDate;
}