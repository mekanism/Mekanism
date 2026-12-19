package mekanism.client.gui.element;

import net.minecraft.client.gui.components.events.GuiEventListener;

public interface PersistentWidget extends GuiEventListener {

    default boolean hasPersistentData() {
        return true;
    }

    void syncFrom(PersistentWidget oldWidget);
}