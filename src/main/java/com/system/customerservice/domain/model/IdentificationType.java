package com.system.customerservice.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum IdentificationType {
    CC("Cédula de Ciudadanía"),
    CE("Cédula de Extranjería"),
    PA("Pasaporte"),
    NIT("Número de Identificación Tributaria");

    private final String description;
}
