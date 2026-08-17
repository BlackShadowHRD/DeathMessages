package DocBoti.deathMessages.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class DeathMessagesFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerLivingEntityEvents.AFTER_DEATH.register(this::onLivingEntityDeath);
    }

    private void onLivingEntityDeath(LivingEntity entity, DamageSource damageSource) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }

        BlockPos deathPosition = player.blockPosition();
        String worldName = player.level().dimension().identifier().toString();

        player.sendSystemMessage(Component.literal(String.format(
                "You died at %d, %d, %d.",
                deathPosition.getX(),
                deathPosition.getY(),
                deathPosition.getZ()
        )));
    }
}
