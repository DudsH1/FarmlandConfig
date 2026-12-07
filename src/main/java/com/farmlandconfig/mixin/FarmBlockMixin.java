
package com.farmlandconfig.mixin;

import com.farmlandconfig.config.FarmlandConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmBlock.class)
public abstract class FarmBlockMixin {

    private static final double TICKS_PER_GAME_DAY = 24000.0;

    /*
     * Controla a hidratacao pela proximidade da agua.
     *
     * Quando allowWaterToMoisturize for false,
     * o Minecraft recebera false ao consultar isNearWater.
     */
    @Inject(
            method = "isNearWater",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void farmlandconfig$controlWaterHydration(
            net.minecraft.world.level.LevelReader level,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {

        if (!FarmlandConfig.isWaterAllowed()) {
            cir.setReturnValue(false);
        }
    }

    /*
     * Substitui a logica original de randomTick.
     *
     * Controla:
     * 1. Hidratacao pela chuva ou pela agua.
     * 2. Reducao gradual da umidade de 7 ate 0.
     * 3. Transformacao da terra completamente seca em dirt.
     */
    @Inject(
            method = "randomTick",
            at = @At("HEAD"),
            cancellable = true
    )
    private void farmlandconfig$controlRandomTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {

        // Cancela a logica original do Minecraft.
        ci.cancel();

        // Consulta a velocidade atual de random ticks do mundo.
        int tickSpeed = level.getGameRules().getInt(
                GameRules.RULE_RANDOMTICKING
        );

        // Com randomTickSpeed igual a zero, nao realizamos alteracoes.
        if (tickSpeed <= 0) {
            return;
        }

        // Um bloco recebe, em media, um random tick a cada:
        // 4096 / randomTickSpeed ticks do jogo.
        double avgTicksPerRandomTick = 4096.0 / tickSpeed;

        int moisture = state.getValue(FarmBlock.MOISTURE);

        /*
         * HIDRATACAO
         *
         * A chuva continua funcionando independentemente
         * da configuracao de agua proxima.
         */
        boolean raining = level.isRainingAt(pos.above());

        boolean waterNearby = FarmlandConfig.isWaterAllowed()
                && FarmBlockAccessor.farmlandconfig$invokeIsNearWater(
                        level,
                        pos
                );

        if (raining || waterNearby) {

            if (moisture < FarmBlock.MAX_MOISTURE) {

                level.setBlock(
                        pos,
                        state.setValue(
                                FarmBlock.MOISTURE,
                                FarmBlock.MAX_MOISTURE
                        ),
                        2
                );
            }

            return;
        }

        /*
         * SECAGEM
         *
         * A umidade vai diminuindo de 7 ate 0.
         * O tempo configurado representa o ciclo completo.
         */
        if (moisture > 0) {

            double wetDurationTicks =
                    FarmlandConfig.getWetDurationDays()
                            * TICKS_PER_GAME_DAY;

            // O ciclo possui sete reducoes de umidade.
            double ticksPerMoistureLevel =
                    wetDurationTicks / FarmBlock.MAX_MOISTURE;

            // Probabilidade de perder um nivel de umidade.
            double moistureDecreaseChance = Math.min(
                    1.0,
                    avgTicksPerRandomTick / ticksPerMoistureLevel
            );

            if (random.nextDouble() < moistureDecreaseChance) {

                level.setBlock(
                        pos,
                        state.setValue(
                                FarmBlock.MOISTURE,
                                moisture - 1
                        ),
                        2
                );
            }

            return;
        }

        /*
         * TRANSFORMACAO EM DIRT
         *
         * A terra precisa estar completamente seca.
         * Plantacoes que preservam a terra arada continuam
         * protegidas pelo comportamento original do Minecraft.
         */

        if (FarmBlockAccessor.farmlandconfig$invokeShouldMaintainFarmland(
                level,
                pos
        )) {
            return;
        }

        double dryDurationTicks =
                FarmlandConfig.getDryToDirtDays()
                        * TICKS_PER_GAME_DAY;

        // Probabilidade de transformar a terra em dirt.
        double dirtConversionChance = Math.min(
                1.0,
                avgTicksPerRandomTick / dryDurationTicks
        );

        if (random.nextDouble() < dirtConversionChance) {

            FarmBlock.turnToDirt(
                    null,
                    state,
                    level,
                    pos
            );
        }
    }
}
