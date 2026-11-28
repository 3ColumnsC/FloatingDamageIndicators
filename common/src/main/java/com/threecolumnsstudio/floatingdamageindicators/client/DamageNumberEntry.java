package com.threecolumnsstudio.floatingdamageindicators.client;

import com.threecolumnsstudio.floatingdamageindicators.DamageType;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public class DamageNumberEntry {
    public static final int LIFETIME = 40;

    public final Vec3 position;
    public final float damage;
    public final DamageType type;
    public final String styleId;
    public int age;
    public final String cachedText;
    public final FormattedCharSequence cachedSequence;

    public DamageNumberEntry(Vec3 position, float damage, DamageType type, String styleId) {
        this.position = position;
        this.damage = Float.isFinite(damage) ? damage : 0;
        this.type = type;
        this.styleId = styleId == null ? "" : styleId;
        this.age = 0;
        String prefix = DamageClassifier.getPrefix(type, this.styleId);
        boolean showNum = ModConfig.get().getEffectiveFormat(type).showDamage;
        String num = showNum ? String.format(Locale.ROOT, "%.1f", this.damage) : "";
        String sep = (!prefix.isEmpty() && !num.isEmpty() && !prefix.endsWith(" ")) ? " " : "";
        String text = prefix + sep + num;
        this.cachedText = text;
        this.cachedSequence = FormattedCharSequence.forward(text, Style.EMPTY);
    }

    public boolean isExpired() {
        return age >= LIFETIME;
    }
}
