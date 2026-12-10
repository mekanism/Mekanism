package mekanism.common.registration.impl;

import mekanism.common.registration.MekanismDeferredHolder;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class DeferredCriterionTrigger<INSTANCE extends CriterionTriggerInstance, TRIGGER extends CriterionTrigger<INSTANCE>> extends MekanismDeferredHolder<CriterionTrigger<?>, TRIGGER> {

    public DeferredCriterionTrigger(ResourceKey<? extends Registry<CriterionTrigger<?>>> registryKey, Identifier name) {
        super(registryKey, name);
    }

    public Criterion<INSTANCE> createCriterion(INSTANCE triggerInstance) {
        return value().createCriterion(triggerInstance);
    }
}