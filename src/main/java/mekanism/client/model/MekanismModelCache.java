package mekanism.client.model;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import mekanism.api.gear.MekaSuitModuleModel;
import mekanism.client.render.armor.MekaSuitArmor;
import mekanism.client.render.armor.MekaSuitArmor.ModuleOBJModelData;
import mekanism.common.Mekanism;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted;
import net.neoforged.neoforge.client.model.obj.ObjGeometry;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

public class MekanismModelCache extends BaseModelCache {

    public static final MekanismModelCache INSTANCE = new MekanismModelCache();
    private final Set<Runnable> callbacks = new HashSet<>();

    public final Identifier MEKATOOL_LEFT_ID = Mekanism.rl("item/meka_tool_left");
    public final Identifier MEKATOOL_RIGHT_ID = Mekanism.rl("item/meka_tool_default");
    private Set<String> overrideLeftMekaToolParts = Collections.emptySet();
    private Set<String> overrideRightMekaToolParts = Collections.emptySet();

    public final OBJModelData MEKASUIT = registerOBJ("entity/mekasuit");
    private final Map<Identifier, ModuleOBJModelData> mekaSuitModules = new HashMap<>();
    @UnmodifiableView
    public final Collection<ModuleOBJModelData> MEKASUIT_MODULES = Collections.unmodifiableCollection(mekaSuitModules.values());

    public final BlockStateModelPartHelper ALARM_BULB = registerJSON("block/industrial_alarm_active_bulb");
    public final BlockStateModelPartHelper ENERGY_CORE = registerJSON("block/energy_core");
    public final BlockStateModelPartHelper LIQUIFIER_BLADE = registerJSON("block/liquifier_blade");
    public final BlockStateModelPartHelper VIBRATOR_SHAFT = registerJSON("block/vibrator_shaft");
    public final BlockStateModelPartHelper PIGMENT_MIXER_SHAFT = registerJSON("block/pigment_mixer_shaft");
    public final BlockStateModelPartHelper TRANSPORTER_BOX = registerJSON("block/transporter_box");

    public final ItemModelHelper LEFT_FREE_RUNNER = registerItemJSON("item/left_free_runner");
    public final ItemModelHelper LEFT_FREE_RUNNER_ARMORED = registerItemJSON("item/left_free_runner_armored");
    public final ItemModelHelper RIGHT_FREE_RUNNER = registerItemJSON("item/right_free_runner");
    public final ItemModelHelper RIGHT_FREE_RUNNER_ARMORED = registerItemJSON("item/right_free_runner_armored");

    public final BlockStateModelPartHelper[] QIO_DRIVES = new BlockStateModelPartHelper[DriveStatus.VALUES.size()];

    private MekanismModelCache() {
        super(Mekanism.MODID);
        for (DriveStatus status : DriveStatus.VALUES) {
            Identifier model = status.getModel();
            if (model != null) {
                QIO_DRIVES[status.ordinal()] = registerJSON(model);
            }
        }
    }

    @Override
    public void onBake(BakingCompleted evt) {
        super.onBake(evt);
        callbacks.forEach(Runnable::run);
        Map<Identifier, ResolvedModel> resolvedModels = evt.getModelBakery().resolvedModels;
        //Look up the override parts from the already loaded mekatool model
        overrideLeftMekaToolParts = calculateOverrideMekaToolParts(resolvedModels.get(MEKATOOL_LEFT_ID));
        overrideRightMekaToolParts = calculateOverrideMekaToolParts(resolvedModels.get(MEKATOOL_RIGHT_ID));
    }

    public void reloadCallback(Runnable callback) {
        callbacks.add(callback);
    }

    @Internal
    void registerMekaSuitModuleModel(MekaSuitModuleModel model) {
        mekaSuitModules.computeIfAbsent(model.location(), id -> register(id, ModuleOBJModelData::new));
    }

    private Set<String> calculateOverrideMekaToolParts(@Nullable ResolvedModel model) {
        if (model != null && model.getTopGeometry() instanceof ObjGeometry geometry) {
            Set<String> overridden = new HashSet<>();
            for (String partName : geometry.getRootComponentNames()) {
                if (partName.contains(MekaSuitArmor.OVERRIDDEN_TAG)) {
                    //Note: We just ignore the pieces here as the override will be rendered as part of the item's model
                    overridden.add(MekaSuitArmor.processOverrideName(partName, "mekatool"));
                }
            }
            return Collections.unmodifiableSet(overridden);
        }
        return Collections.emptySet();
    }

    public Set<String> getOverrideMekaToolParts(boolean left) {
        return left ? overrideLeftMekaToolParts : overrideRightMekaToolParts;
    }
}
