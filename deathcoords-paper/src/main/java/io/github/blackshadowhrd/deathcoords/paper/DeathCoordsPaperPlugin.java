package io.github.blackshadowhrd.deathcoords.paper;

import com.mojang.brigadier.Command;
import io.github.blackshadowhrd.deathcoords.core.DeathLocation;
import io.github.blackshadowhrd.deathcoords.core.DimensionNames;
import io.github.blackshadowhrd.deathcoords.core.LastDeathStore;
import io.github.blackshadowhrd.deathcoords.core.YamlLastDeathPersistence;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.IOException;
import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class DeathCoordsPaperPlugin extends JavaPlugin implements Listener {
    private static final NamespacedKey OVERWORLD = NamespacedKey.minecraft("overworld");
    private static final NamespacedKey NETHER = NamespacedKey.minecraft("the_nether");
    private static final NamespacedKey END = NamespacedKey.minecraft("the_end");
    private static final Component COPY_HOVER = Component.text("Click to copy coordinates");
    private static final Component PLAYER_ONLY = Component.text("This command can only be used by a player.");
    private static final Component NO_DEATH = Component.text("No death location has been recorded yet.");

    private final LastDeathStore lastDeaths = new LastDeathStore();
    private YamlLastDeathPersistence persistence;
    private boolean persistenceEnabled;

    @Override
    public void onEnable() {
        persistence = new YamlLastDeathPersistence(getDataFolder().toPath().resolve("last-deaths.yml"));
        persistenceEnabled = loadLastDeaths();

        getServer().getPluginManager().registerEvents(this, this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
            event.registrar().register(
                Commands.literal("deathcoords")
                    .then(Commands.literal("version").executes(context -> showVersion(context.getSource())))
                    .then(Commands.literal("last").executes(context -> showLastDeath(context.getSource())))
                    .build()
            )
        );
    }

    @Override
    public void onDisable() {
        saveLastDeaths("during plugin shutdown");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Location location = player.getLocation();
        DeathLocation death = new DeathLocation(
            location.getBlockX(),
            location.getBlockY(),
            location.getBlockZ(),
            dimensionName(location.getWorld().getKey())
        );

        lastDeaths.record(player.getUniqueId(), death);
        saveLastDeaths("after recording a death");
        player.sendMessage(locationMessage("You died at ", death));
    }

    private boolean loadLastDeaths() {
        try {
            lastDeaths.replaceAll(persistence.load(getLogger()::warning));
            return true;
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE,
                "Could not load last-deaths.yml; persistence is disabled to preserve the existing file.",
                exception);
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
            getLogger().log(Level.SEVERE,
                "Could not save last-deaths.yml " + operation + "; in-memory data is retained.",
                exception);
        }
    }

    private int showVersion(CommandSourceStack source) {
        if (!(source.getSender() instanceof Player player)) {
            source.getSender().sendMessage(PLAYER_ONLY);
            return Command.SINGLE_SUCCESS;
        }
        player.sendMessage(Component.text("DeathCoords version " + getPluginMeta().getVersion()));
        return Command.SINGLE_SUCCESS;
    }

    private int showLastDeath(CommandSourceStack source) {
        if (!(source.getSender() instanceof Player player)) {
            source.getSender().sendMessage(PLAYER_ONLY);
            return Command.SINGLE_SUCCESS;
        }
        lastDeaths.get(player.getUniqueId())
            .ifPresentOrElse(
                death -> player.sendMessage(locationMessage("Your last death was at ", death)),
                () -> player.sendMessage(NO_DEATH)
            );
        return Command.SINGLE_SUCCESS;
    }

    private static Component locationMessage(String prefix, DeathLocation death) {
        Component coordinates = Component.text(death.coordinatesText())
            .decorate(TextDecoration.UNDERLINED)
            .clickEvent(ClickEvent.copyToClipboard(death.clipboardText()))
            .hoverEvent(HoverEvent.showText(COPY_HOVER));
        return Component.text(prefix)
            .append(coordinates)
            .append(Component.text(" in the " + death.dimension() + "."));
    }

    private static String dimensionName(NamespacedKey key) {
        if (key.equals(OVERWORLD)) {
            return "Overworld";
        }
        if (key.equals(NETHER)) {
            return "Nether";
        }
        if (key.equals(END)) {
            return "End";
        }
        return DimensionNames.fromPath(key.getKey());
    }
}
