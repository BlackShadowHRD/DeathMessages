package io.github.blackshadowhrd.deathcoords.fabric;

import com.mojang.brigadier.Command;
import io.github.blackshadowhrd.deathcoords.core.DeathLocation;
import io.github.blackshadowhrd.deathcoords.core.DimensionNames;
import io.github.blackshadowhrd.deathcoords.core.LastDeathStore;
import io.github.blackshadowhrd.deathcoords.core.YamlLastDeathPersistence;
import java.io.IOException;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DeathCoordsFabric implements DedicatedServerModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("DeathCoords");
    private static final Component COPY_HOVER = Component.literal("Click to copy coordinates");
    private static final Component PLAYER_ONLY = Component.literal("This command can only be used by a player.");
    private static final Component NO_DEATH = Component.literal("No death location has been recorded yet.");

    private final LastDeathStore lastDeaths = new LastDeathStore();
    private YamlLastDeathPersistence persistence;
    private boolean persistenceEnabled;
    private String version;

    @Override
    public void onInitializeServer() {
        FabricLoader loader = FabricLoader.getInstance();
        version = loader.getModContainer("deathcoords")
            .orElseThrow(() -> new IllegalStateException("DeathCoords mod metadata is unavailable"))
            .getMetadata()
            .getVersion()
            .getFriendlyString();
        persistence = new YamlLastDeathPersistence(
            loader.getConfigDir().resolve("deathcoords").resolve("last-deaths.yml")
        );
        persistenceEnabled = loadLastDeaths();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(
                Commands.literal("deathcoords")
                    .then(Commands.literal("version").executes(context -> showVersion(context.getSource())))
                    .then(Commands.literal("last").executes(context -> showLastDeath(context.getSource())))
            )
        );
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
            saveLastDeaths("during server shutdown")
        );
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player) {
                recordDeath(player);
            }
        });
    }

    private void recordDeath(ServerPlayer player) {
        BlockPos position = player.blockPosition();
        DeathLocation death = new DeathLocation(
            position.getX(),
            position.getY(),
            position.getZ(),
            dimensionName(player.level().dimension())
        );

        lastDeaths.record(player.getUUID(), death);
        saveLastDeaths("after recording a death");
        player.sendSystemMessage(locationMessage("You died at ", death));
    }

    private boolean loadLastDeaths() {
        try {
            lastDeaths.replaceAll(persistence.load(LOGGER::warn));
            return true;
        } catch (IOException exception) {
            LOGGER.error("Could not load last-deaths.yml; persistence is disabled to preserve the existing file.", exception);
            return false;
        }
    }

    private void saveLastDeaths(String operation) {
        if (!persistenceEnabled) {
            return;
        }
        try {
            persistence.save(lastDeaths.snapshot());
        } catch (IOException exception) {
            LOGGER.error("Could not save last-deaths.yml {}; in-memory data is retained.", operation, exception);
        }
    }

    private int showVersion(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendSystemMessage(PLAYER_ONLY);
            return Command.SINGLE_SUCCESS;
        }
        player.sendSystemMessage(Component.literal("DeathCoords version " + version));
        return Command.SINGLE_SUCCESS;
    }

    private int showLastDeath(CommandSourceStack source) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendSystemMessage(PLAYER_ONLY);
            return Command.SINGLE_SUCCESS;
        }
        lastDeaths.get(player.getUUID())
            .ifPresentOrElse(
                death -> player.sendSystemMessage(locationMessage("Your last death was at ", death)),
                () -> player.sendSystemMessage(NO_DEATH)
            );
        return Command.SINGLE_SUCCESS;
    }

    private static Component locationMessage(String prefix, DeathLocation death) {
        MutableComponent coordinates = Component.literal(death.coordinatesText())
            .withStyle(style -> style
                .withUnderlined(true)
                .withClickEvent(new ClickEvent.CopyToClipboard(death.clipboardText()))
                .withHoverEvent(new HoverEvent.ShowText(COPY_HOVER))
            );
        return Component.literal(prefix)
            .append(coordinates)
            .append(Component.literal(" in the " + death.dimension() + "."));
    }

    private static String dimensionName(ResourceKey<Level> key) {
        if (key.equals(Level.OVERWORLD)) {
            return "Overworld";
        }
        if (key.equals(Level.NETHER)) {
            return "Nether";
        }
        if (key.equals(Level.END)) {
            return "End";
        }
        return DimensionNames.fromPath(key.identifier().getPath());
    }
}
