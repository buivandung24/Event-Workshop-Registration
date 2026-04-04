package com.dung.event_workshop.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddOnDto {

    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private boolean selected;
}