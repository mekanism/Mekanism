package mekanism.client.lang;

import java.util.List;
import mekanism.client.lang.FormatSplitter.Component;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public abstract class ConvertibleLanguageProvider extends LanguageProvider {

    public ConvertibleLanguageProvider(PackOutput output, String locale) {
        super(output, locale);
    }

    public abstract void convert(String key, String raw, List<Component> splitEnglish);

    @Override
    protected void addTranslations() {
    }
}