package com.threecolumnsstudio.floatingdamageindicators;

import java.util.Locale;

public enum HealTargets {
    PLAYERS,
    ALL,
    SELF;

    public static HealTargets parse(String value) {
        if (value == null) {
            return ALL;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ALL;
        }
    }

    public String translationKey() {
        return "floatingdamageindicators.config.heal_targets." + name().toLowerCase(Locale.ROOT);
    }
}
