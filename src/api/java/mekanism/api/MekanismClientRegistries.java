package mekanism.api;

import mekanism.api.gear.MekaSuitModuleModel;
import mekanism.api.gear.ModuleData;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

/// A class that exposes static references to Client side Mekanism registries. It is still advised that you register things with [RegisterEvent] or
/// [DependentDeferredRegister], but queries and iterations can use this.
///
/// Vanilla's client registries can be found in [BuiltInClientRegistries], and their keys in [ClientRegistries].
///
/// Neo's client registries can be found in [NeoForgeClientRegistries].
///
/// @since 10.8.1
public class MekanismClientRegistries {

    private MekanismClientRegistries() {
    }

    /// Gets the Registry for adding custom [models for MekaSuit modules][MekaSuitModuleModel].
    ///
    /// @implNote The callbacks are added via the modify event in ClientRegistration to avoid having to expose as much implementation details to the API.
    /// @see Keys#MEKA_SUIT_MODULE_MODEL
    public static final Registry<MekaSuitModuleModel> MEKA_SUIT_MODULE_MODEL = new RegistryBuilder<>(Keys.MEKA_SUIT_MODULE_MODEL).create();


    public static final class Keys {

        private Keys() {
        }

        /// Gets the [ResourceKey] representing the name of the Registry for adding custom [models for MekaSuit modules][MekaSuitModuleModel].
        ///
        /// @apiNote When registering the model for the [ModuleData] using [DependentDeferredRegister], use this field to get access to the [ResourceKey], and
        /// [MekanismRegistries.Keys#MODULES] as the dependency.
        public static final ResourceKey<Registry<MekaSuitModuleModel>> MEKA_SUIT_MODULE_MODEL = key("meka_suit_module_model");

        private static <T> ResourceKey<Registry<T>> key(String path) {
            return ResourceKey.createRegistryKey(ClientRegistries.ROOT_REGISTRY_NAME, Identifier.fromNamespaceAndPath(MekanismAPI.MEKANISM_MODID, path));
        }
    }
}