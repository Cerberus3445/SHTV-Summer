package ru.shtvcamp.summer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignSquadRequest {

    private Integer userId;

    private Integer squad;
}
