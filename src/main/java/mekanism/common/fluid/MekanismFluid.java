package mekanism.common.fluid;

import java.util.function.Supplier;
import mekanism.common.base.IChemicalConstant;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.datamaps.builtin.FluidTemperature;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import org.jspecify.annotations.Nullable;

public class MekanismFluid extends BaseFlowingFluid {

    private static final int WATER_VISCOSITY = 1_000;
    private static final int WATER_DENSITY = 1_000;
    private static final int LAVA_DENSITY = 3_000;

    @Nullable
    private final IChemicalConstant chemicalConstant;

    public MekanismFluid(Fluid.Properties properties, @Nullable Supplier<? extends LiquidBlock> block) {
        this(properties, block, null);
    }

    //TODO - 26.4: Re-implement some sort of logic for movement that doesn't rely on the legacy viscosity/density numbers
    @Deprecated
    public MekanismFluid(Fluid.Properties properties, @Nullable Supplier<? extends LiquidBlock> block, @Nullable IChemicalConstant chemicalConstant) {
        this.chemicalConstant = chemicalConstant;
        super(properties, block);
    }

    @Override
    public double getFlowScale(Level level) {
        //Just mirror slow lava as most of our movement logic is based on it/water
        return LavaFluid.SLOW_FLOW_SCALE;
    }

    @Override
    protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
        super.entityInside(level, pos, entity, effectApplier);
        FluidTemperature temperature = builtInRegistryHolder().getData(NeoForgeDataMaps.FLUID_TEMPERATURES);
        if (temperature != null) {
            if (temperature.kelvin() >= 1_300) {
                //If the temperature is as hot or hotter than lava, apply the same effects as lava would
                effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
                effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
                effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, Entity::lavaHurt);
            } else if (temperature.kelvin() <= 273) {
                //Not technically in powdered snow but good enough
                effectApplier.apply(InsideBlockEffectType.FREEZE);
            }
        }
    }

    private int getViscosity() {
        return chemicalConstant == null ? WATER_VISCOSITY : chemicalConstant.viscosity();
    }

    private int getDensity() {
        return chemicalConstant == null ? WATER_DENSITY : Math.round(chemicalConstant.density());
    }

    @Override
    public void setItemMovement(ItemEntity entity) {
        if (getViscosity() <= WATER_VISCOSITY) {
            super.setItemMovement(entity);
        } else {
            entity.setFluidMovement(.95F);
        }
    }

    @Override
    public boolean move(LivingEntity entity, Vec3 input, double gravity) {
        double oldY = entity.getY();
        boolean isFalling = entity.getDeltaMovement().y <= 0.0;
        float speed = 0.02F;
        if (builtInRegistryHolder().is(FluidTags.SWIMMABLE)) {
            speed *= (float) entity.getAttributeValue(NeoForgeMod.SWIM_SPEED);
        }

        entity.moveRelative(speed, input);
        entity.move(MoverType.SELF, entity.getDeltaMovement());

        int viscosity = getViscosity();
        //Mirror dolphin's grace if no viscosity
        double slowDown = viscosity == 0 ? 0.96 : Math.clamp(0.8 * WATER_VISCOSITY / Math.max(1D, getViscosity()), 0.4, 0.9);

        Vec3 movement = entity.getDeltaMovement();
        if (viscosity <= WATER_VISCOSITY || entity.getFluidHeight(this) <= entity.getFluidJumpThreshold()) {
            movement = movement.multiply(slowDown, 0.8, slowDown);
            entity.setDeltaMovement(entity.getFluidFallingAdjustedMovement(gravity, isFalling, movement));
        } else {
            entity.setDeltaMovement(movement.scale(slowDown));
        }

        if (gravity != 0.0) {
            int density = getDensity();
            if (density > WATER_DENSITY) {
                //Scale based on how lava effects the movement
                entity.addDeltaMovement(new Vec3(0, (-gravity / 4) * LAVA_DENSITY / density, 0));
            }
        }
        entity.jumpOutOfFluid(oldY);
        return true;
    }
}