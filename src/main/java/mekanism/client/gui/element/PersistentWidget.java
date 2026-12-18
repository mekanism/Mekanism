package mekanism.client.gui.element;

import net.minecraft.client.gui.components.events.GuiEventListener;

public interface PersistentWidget extends GuiEventListener {

    boolean hasPersistentData();

    void syncFrom(PersistentWidget oldWidget);
}