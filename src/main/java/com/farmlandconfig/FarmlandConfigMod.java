
package com.farmlandconfig;

import com.farmlandconfig.config.FarmlandConfig;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod("farmlandconfig")
public class FarmlandConfigMod {

    public FarmlandConfigMod() {

        NeoForge.EVENT_BUS.addListener(this::onServerStarting);

        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);

        NeoForge.EVENT_BUS.addListener(this::onFarmlandTrample);
    }

    private void onServerStarting(ServerStartingEvent event) {

        FarmlandConfig.load();
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {

        FarmlandConfig.load();
    }

    private void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {

        if (!(event.getLevel() instanceof Level level) || level.isClientSide) {
            return;
        }

        if (!FarmlandConfig.isTramplingAllowed()) {

            event.setCanceled(true);
            return;
        }

        if (!FarmlandConfig.isFeatherFallingProtectionEnabled()) {
            return;
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        var featherFalling = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FEATHER_FALLING);

        if (EnchantmentHelper.getEnchantmentLevel(featherFalling, player) > 0) {

            event.setCanceled(true);
        }
    }
}
