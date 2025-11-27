package dev.xpepelok.weather.data.unit;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum UnitType {
    STANDARD("standard"),
    IMPERIAL("imperial"),
    METRIC("metric");
    String name;

    public static final UnitType[] VALUES = values();
}
