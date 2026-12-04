package com.tr4nce.rabbittools.torch;

import com.tr4nce.rabbittools.RabbitTools;
import com.tr4nce.rabbittools.items.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ProtectionTorches {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RabbitTools.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RabbitTools.MODID);

    public static final DeferredBlock<ProtectionTorchBlock> GIANT = BLOCKS.register("giant_torch",
            () -> new ProtectionTorchBlock(32, 1.2, 12, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)));
    public static final DeferredBlock<ProtectionTorchBlock> COMPRESSED = BLOCKS.register("compressed_giant_torch",
            () -> new ProtectionTorchBlock(64, 1.5, 15, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH)));
    static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProtectionTorchEntity>> BLOCK_ENTITY =
            BLOCK_ENTITIES.register("protection_torch", () ->
                    BlockEntityType.Builder.of(ProtectionTorchEntity::new, GIANT.get(), COMPRESSED.get()).build(null));

    private ProtectionTorches() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ModItems.ITEMS.register(GIANT.getId().getPath(), () -> new ProtectionTorchItem(GIANT.get()));
        ModItems.ITEMS.register(COMPRESSED.getId().getPath(), () -> new ProtectionTorchItem(COMPRESSED.get()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProtectionTorches::checkNaturalSpawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ProtectionTorches::finalizeNaturalSpawn);
    }

    private static void checkNaturalSpawn(MobSpawnEvent.PositionCheck event) {
        if (blocksSpawn(event.getEntity(), event.getLevel(), event.getSpawnType(),
                event.getEntity().blockPosition())) {
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        }
    }

    // Some natural spawners, including phantoms, skip the position check.
    private static void finalizeNaturalSpawn(FinalizeSpawnEvent event) {
        if (blocksSpawn(event.getEntity(), event.getLevel(), event.getSpawnType(),
                BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
            event.setSpawnCancelled(true);
        }
    }

    private static boolean blocksSpawn(Mob mob, ServerLevelAccessor level, MobSpawnType type, BlockPos pos) {
        return type == MobSpawnType.NATURAL
                && (mob instanceof Enemy || mob.getType().getCategory() == MobCategory.MONSTER)
                && TorchProtection.get(level.getLevel()).contains(pos);
    }
}
