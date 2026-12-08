package com.threecolumnsstudio.floatingdamageindicators.client;

import com.threecolumnsstudio.floatingdamageindicators.CustomDamageTypeStyles;
import com.threecolumnsstudio.floatingdamageindicators.DamageType;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig.FormatEntry;

import java.util.Objects;

public final class DamageClassifier {
    private DamageClassifier() {}

    public static int getColor(DamageType type) {
        Objects.requireNonNull(type);
        FormatEntry format = ModConfig.get().getEffectiveFormat(type);
        return 0xFF000000 | ModConfig.parseColorRgb(format.color, type.defaultColor());
    }

    public static int getColor(DamageType type, String styleId) {
        Objects.requireNonNull(type);
        if (supportsStyle(type)) {
            CustomDamageTypeStyles.StyleEntry style = CustomDamageTypeStyles.getStyleFor(styleId);
            if (style != null && style.color() != null) {
                return 0xFF000000 | ModConfig.parseColorRgb(style.color(), type.defaultColor());
            }
        }
        return getColor(type);
    }

    public static String getPrefix(DamageType type) {
        Objects.requireNonNull(type);
        FormatEntry format = ModConfig.get().getEffectiveFormat(type);
        return ModConfig.sanitizePrefix(type, format.prefix);
    }

    public static String getPrefix(DamageType type, String styleId) {
        Objects.requireNonNull(type);
        if (type != DamageType.RECEIVING && supportsStyle(type)) {
            CustomDamageTypeStyles.StyleEntry style = CustomDamageTypeStyles.getStyleFor(styleId);
            if (style != null && style.prefix() != null) {
                return style.prefix();
            }
        }
        return getPrefix(type);
    }

    public static boolean shouldShowNumber(DamageType type, String styleId) {
        Objects.requireNonNull(type);
        if (type != DamageType.RECEIVING && supportsStyle(type)) {
            CustomDamageTypeStyles.StyleEntry style = CustomDamageTypeStyles.getStyleFor(styleId);
            if (style != null && style.showDamage() != null) {
                return style.showDamage();
            }
        }
        return ModConfig.get().getEffectiveFormat(type).showDamage;
    }

    private static boolean supportsStyle(DamageType type) {
        return type != DamageType.CRITICAL && type != DamageType.INSTANT_KILL && type != DamageType.HEAL
            && type != DamageType.POISON;
    }
}
