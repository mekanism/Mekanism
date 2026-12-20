package mekanism.common.base;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import mekanism.common.Mekanism;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.minecraft.server.permissions.Permissions;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.handler.NeoPermissionProviderCheck;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContextKey;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode.PermissionResolver;
import net.neoforged.neoforge.server.permission.nodes.PermissionType;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

public class MekanismPermissions {

    private static final List<PermissionNode<?>> NODES_TO_REGISTER = new ArrayList<>();
    private static final PermissionResolver<Boolean> PLAYER_IS_OP = (target, _, _) -> target != null && target.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    private static final PermissionResolver<Boolean> ALWAYS_TRUE = (_, _, _) -> true;

    public static final PermissionNode<Boolean> BYPASS_SECURITY = node("bypass_security", PermissionTypes.BOOLEAN, (target, _, _) -> {
        if (target == null) {
            return false;
        }
        ServerPlayer player = target.player();
        return player != null && player.level().getServer().getPlayerList().isOp(player.nameAndId());
    });

    //Commands
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND = commandNode(node("command", PermissionTypes.BOOLEAN, ALWAYS_TRUE));

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_BUILD = nodeOpCommand("build");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_BUILD_REMOVE = nodeSubCommand(COMMAND_BUILD, "remove");

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_CHUNK = nodeOpCommand("chunk");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_CHUNK_CLEAR = nodeSubCommand(COMMAND_CHUNK, "clear");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_CHUNK_FLUSH = nodeSubCommand(COMMAND_CHUNK, "flush");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_CHUNK_UNWATCH = nodeSubCommand(COMMAND_CHUNK, "unwatch");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_CHUNK_WATCH = nodeSubCommand(COMMAND_CHUNK, "watch");

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_DEBUG = nodeOpCommand("debug");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_FORCE_RETROGEN = nodeOpCommand("force_retrogen");

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_GIVE_GEAR = nodeOpCommand("give_gear");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_GIVE_GEAR_OTHERS = nodeSubCommand(COMMAND_GIVE_GEAR, "others");

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION = nodeOpCommand("radiation");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_ADD = nodeSubCommand(COMMAND_RADIATION, "add");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_ADD_ENTITY = nodeSubCommand(COMMAND_RADIATION, "add_entity");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_ADD_ENTITY_OTHERS = nodeSubCommand(COMMAND_RADIATION_ADD_ENTITY, "others");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_GET = nodeSubCommand(COMMAND_RADIATION, "get");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_HEAL = nodeSubCommand(COMMAND_RADIATION, "heal");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_HEAL_OTHERS = nodeSubCommand(COMMAND_RADIATION_HEAL, "others");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_REDUCE = nodeSubCommand(COMMAND_RADIATION, "reduce");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_REDUCE_OTHERS = nodeSubCommand(COMMAND_RADIATION_REDUCE, "others");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_RADIATION_REMOVE_ALL = nodeSubCommand(COMMAND_RADIATION, "remove.all");

    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_TEST_RULES = nodeOpCommand("test_rules");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_TP = nodeOpCommand("tp");
    public static final NeoPermissionProviderCheck<CommandSourceStack> COMMAND_TP_POP = nodeOpCommand("tp_pop");

    private static NeoPermissionProviderCheck<CommandSourceStack> nodeOpCommand(String nodeName) {
        return commandNode(node("command." + nodeName, PermissionTypes.BOOLEAN, PLAYER_IS_OP));
    }

    private static NeoPermissionProviderCheck<CommandSourceStack> nodeSubCommand(NeoPermissionProviderCheck<CommandSourceStack> rawParent, String nodeName) {
        if (rawParent.check() instanceof CommandPermissionNode(PermissionNode<Boolean> parent)) {
            String fullParentName = parent.getNodeName();
            //Strip the modid from the parent's node name
            String parentName = fullParentName.substring(fullParentName.indexOf('.') + 1);
            //Because sub commands can assume that the parent was checked before getting to them, we can have a default resolver of always true
            // The main benefit for them to have their own node is just in case someone wants to do more restricting
            return commandNode(node(parentName + "." + nodeName, parent.getType(), ALWAYS_TRUE));
        }
        throw new IllegalArgumentException("Unable to retrieve parent node: " + nodeName);
    }

    @SafeVarargs
    private static <T> PermissionNode<T> node(String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<T>... dynamics) {
        PermissionNode<T> node = new PermissionNode<>(Mekanism.MODID, nodeName, type, defaultResolver, dynamics);
        NODES_TO_REGISTER.add(node);
        return node;
    }

    public static void registerPermissionNodes(PermissionGatherEvent.Nodes event) {
        event.addNodes(NODES_TO_REGISTER);
    }

    private static NeoPermissionProviderCheck<CommandSourceStack> commandNode(PermissionNode<Boolean> node) {
        return new NeoPermissionProviderCheck<>(new CommandPermissionNode(node));
    }

    public record CommandPermissionNode(PermissionNode<Boolean> node) implements Predicate<PermissionSetSupplier> {

        @Override
        public boolean test(PermissionSetSupplier target) {
            return target.getPermission(node);
        }
    }
}