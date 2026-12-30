package mekanism.api.gear;

import mekanism.api.MekanismAPI;
import mekanism.api.gear.IHUDElement.HUDColor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/// Helper class for interacting with and creating custom modules on the client side. Do not try to interact with this class on the server side.
///
/// @see IClientModuleHelper#INSTANCE
/// @since 10.8.0
public interface IClientModuleHelper {

    /// Provides access to Mekanism's implementation of [IClientModuleHelper].
    IClientModuleHelper INSTANCE = MekanismAPI.getService(IClientModuleHelper.class);

    /// Helper method to create a HUD element with a given icon, text, and color.
    ///
    /// @param icon  Element sprite, bound to the gui atlas.
    /// @param text  Text to display.
    /// @param color Color to render the icon and text in.
    ///
    /// @return A new HUD element.
    IHUDElement hudElement(Identifier icon, Component text, HUDColor color);

    /// Helper method to create a HUD element representing an enabled state with a given icon.
    ///
    /// @param icon          Element sprite, bound to the gui atlas.
    /// @param enabled`true` if the element should use the enabled text and color, `false` if it should use the disabled text and color.
    ///
    /// @return A new HUD element.
    IHUDElement hudElementEnabled(Identifier icon, boolean enabled);

    /// Helper method to create a HUD element representing a ratio with a given icon.
    ///
    /// @param icon  Element sprite, bound to the gui atlas.
    /// @param ratio Ratio. Values below 0.1 will display using [HUDColor#DANGER], values above 0.1 and below 0.2 will display using [HUDColor#WARNING], and values above
    /// 0.2 will display using [HUDColor#REGULAR].
    ///
    /// @return A new HUD element.
    IHUDElement hudElementPercent(Identifier icon, double ratio);
}