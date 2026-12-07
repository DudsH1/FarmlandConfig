
package com.farmlandconfig.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FarmBlock.class)
public interface FarmBlockAccessor {

    // Permite consultar a agua proxima utilizando a verificacao original do Minecraft.
    @Invoker("isNearWater")
    static boolean farmlandconfig$invokeIsNearWater(
            LevelReader level,
            BlockPos pos
    ) {
        throw new AssertionError();
    }

    // Permite verificar se existe um cultivo que deve preservar a terra arada.
    @Invoker("shouldMaintainFarmland")
    static boolean farmlandconfig$invokeShouldMaintainFarmland(
            BlockGetter level,
            BlockPos pos
    ) {
        throw new AssertionError();
    }
}
