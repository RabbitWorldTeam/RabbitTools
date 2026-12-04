package com.tr4nce.rabbittools.torch;

import com.tr4nce.rabbittools.RabbitTools;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public final class ProtectionTorchJade implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(Provider.INSTANCE, ProtectionTorchBlock.class);
    }

    private enum Provider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (accessor.getBlockEntity() instanceof ProtectionTorchEntity torch) {
                tooltip.add(Component.translatable("tooltip.rabbittools.torch.owner", torch.ownerName()));
                tooltip.add(torch.range().description());
            }
        }

        @Override
        public ResourceLocation getUid() {
            return RabbitTools.loc("protection_torch");
        }
    }
}
