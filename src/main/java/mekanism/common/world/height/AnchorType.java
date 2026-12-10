package mekanism.common.world.height;

import mekanism.api.text.IHasTranslationKey.IHasEnumNameTranslationKey;
import mekanism.api.text.ILangEntry;
import mekanism.common.MekanismLang;
import net.minecraft.world.level.levelgen.VerticalAnchor;

public enum AnchorType implements IHasEnumNameTranslationKey {
    ABSOLUTE(MekanismLang.ANCHOR_TYPE_ABSOLUTE, (_, value) -> value),
    ABOVE_BOTTOM(MekanismLang.ANCHOR_TYPE_ABOVE_BOTTOM, (context, value) -> context.minY() + value),
    BELOW_TOP(MekanismLang.ANCHOR_TYPE_BELOW_TOP, (context, value) -> context.height() - 1 + context.minY() - value);

    private final ILangEntry langEntry;
    private final YResolver yResolver;

    AnchorType(ILangEntry langEntry, YResolver yResolver) {
        this.langEntry = langEntry;
        this.yResolver = yResolver;
    }

    public int resolveY(VerticalAnchor.Context context, int value) {
        return yResolver.resolve(context, value);
    }

    @Override
    public String getTranslationKey() {
        return langEntry.getTranslationKey();
    }

    @FunctionalInterface
    private interface YResolver {

        int resolve(VerticalAnchor.Context context, int value);
    }
}