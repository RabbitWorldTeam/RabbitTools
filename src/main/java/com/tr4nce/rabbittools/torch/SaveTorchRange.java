package com.tr4nce.rabbittools.torch;

import com.tr4nce.rabbittools.RabbitTools;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public record SaveTorchRange(ResourceLocation dimension, BlockPos pos, TorchRange range) implements CustomPacketPayload {
    private static final Type<SaveTorchRange> TYPE = new Type<>(RabbitTools.loc("save_torch_range"));
    private static final StreamCodec<FriendlyByteBuf, SaveTorchRange> CODEC = StreamCodec.of(
            (buf, packet) -> {
                buf.writeResourceLocation(packet.dimension);
                buf.writeBlockPos(packet.pos);
                buf.writeVarInt(packet.range.radius());
                buf.writeVarInt(packet.range.up());
                buf.writeVarInt(packet.range.down());
            },
            buf -> new SaveTorchRange(buf.readResourceLocation(), buf.readBlockPos(),
                    new TorchRange(buf.readVarInt(), buf.readVarInt(), buf.readVarInt())));

    public static void register(PayloadRegistrar registrar) {
        registrar.playToServer(TYPE, CODEC, SaveTorchRange::handle);
    }

    @Override
    public Type<SaveTorchRange> type() {
        return TYPE;
    }

    private static void handle(SaveTorchRange packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || player.isSpectator()) return;
            var level = player.serverLevel();
            if (!level.dimension().location().equals(packet.dimension)
                    || !level.hasChunkAt(packet.pos) || !player.canInteractWithBlock(packet.pos, 0)) return;
            if (level.getBlockEntity(packet.pos) instanceof ProtectionTorchEntity torch && torch.isOwner(player)
                    && packet.range.isValid(torch.torch().maxRadius())) torch.updateRange(packet.range);
        });
    }
}
