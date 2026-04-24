package com.system.customerservice.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CustomerStatus {
    A("Active"),
    I("Inactive");

    private final String description;
}
