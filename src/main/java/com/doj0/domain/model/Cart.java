package com.doj0.domain.model;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Cart {

    private UUID id;
    private Map<UUID, CartItem> items;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean checkedOut;
}
