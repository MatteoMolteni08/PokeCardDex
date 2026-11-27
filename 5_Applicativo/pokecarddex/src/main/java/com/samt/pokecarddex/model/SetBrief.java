package com.samt.pokecarddex.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class SetBrief {
    private String id;
    private String name;
    private String logo;
    private String symbol;
    private CardCount cardCount;
}
