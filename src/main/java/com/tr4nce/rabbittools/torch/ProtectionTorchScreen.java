package com.tr4nce.rabbittools.torch;

import com.tr4nce.rabbittools.RabbitTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RabbitTools.MODID, value = Dist.CLIENT)
public final class ProtectionTorchScreen extends Screen {
    private static final String KEY = "screen.rabbittools.torch.";
    private static Preview preview;
    private final Level level;
    private final BlockPos pos;
    private final boolean owner;
    private final int maxRadius;
    private final TorchRange original;
    private TorchRange draft;
    private EditBox radius;
    private EditBox up;
    private EditBox down;
    private Button save;
    private boolean showing = true;

    private ProtectionTorchScreen(ProtectionTorchEntity torch, Player player) {
        super(torch.getBlockState().getBlock().getName());
        level = player.level();
        pos = torch.getBlockPos();
        owner = torch.isOwner(player) && !player.isSpectator();
        maxRadius = torch.torch().maxRadius();
        original = torch.range();
        draft = original;
    }

    static void open(ProtectionTorchEntity torch, Player player) {
        Minecraft.getInstance().setScreen(new ProtectionTorchScreen(torch, player));
    }

    @Override
    protected void init() {
        int left = width / 2 - 105;
        int top = height / 2 - 64;
        radius = rangeInput(left, top, draft.radius(), "radius");
        up = rangeInput(left, top + 24, draft.up(), "up");
        down = rangeInput(left, top + 48, draft.down(), "down");
        save = addRenderableWidget(Button.builder(Component.translatable(KEY + "save"), button -> save())
                .bounds(width / 2 + 7, top + 96, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(left, top + 96, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "preview"), button -> {
            showing = !showing;
            refresh();
        }).bounds(left, top + 120, 210, 20).build());
        radius.setResponder(value -> refresh());
        up.setResponder(value -> refresh());
        down.setResponder(value -> refresh());
        refresh();
    }

    private EditBox rangeInput(int x, int y, int value, String label) {
        EditBox edit = new EditBox(font, x + 155, y, 55, 20, Component.translatable(KEY + label));
        edit.setMaxLength(3);
        edit.setFilter(text -> text.matches("[0-9]*"));
        edit.setValue(Integer.toString(value));
        edit.setEditable(owner);
        return addRenderableWidget(edit);
    }

    private void refresh() {
        TorchRange entered = new TorchRange(number(radius), number(up), number(down));
        boolean valid = entered.isValid(maxRadius);
        save.active = owner && valid;
        if (valid) draft = entered;
        preview = showing ? new Preview(level, pos, draft, Long.MAX_VALUE) : null;
    }

    private static int number(EditBox input) {
        return input.getValue().isEmpty() ? -1 : Integer.parseInt(input.getValue());
    }

    private void save() {
        if (!save.active) return;
        PacketDistributor.sendToServer(new SaveTorchRange(level.dimension().location(), pos, draft));
        closeWithPreview(draft);
    }

    @Override
    public void onClose() {
        closeWithPreview(original);
    }

    private void closeWithPreview(TorchRange range) {
        super.onClose();
        preview = showing ? new Preview(level, pos, range, System.nanoTime() + 15_000_000_000L) : null;
    }

    @Override
    public void removed() {
        preview = null;
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(width / 2 - 115, height / 2 - 88, width / 2 + 115, height / 2 + 85, 0xDB101010);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int top = height / 2 - 64;
        int left = width / 2 - 105;
        graphics.drawCenteredString(font, title, width / 2, top - 16, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(KEY + "radius", maxRadius), left, top + 6, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(KEY + "up", TorchRange.MAX_VERTICAL), left, top + 30, 0xFFFFFF);
        graphics.drawString(font, Component.translatable(KEY + "down", TorchRange.MAX_VERTICAL), left, top + 54, 0xFFFFFF);
        int size = 2 * draft.radius() + 1;
        int layers = (int) draft.bounds(pos, level).getYsize();
        Component summary = !owner ? Component.translatable(KEY + "read_only")
                : !save.active ? Component.translatable(KEY + "invalid")
                : Component.translatable(KEY + "size", size, layers, size);
        graphics.drawCenteredString(font, summary, width / 2, top + 77, 0xFFFFFF);
    }

    @SubscribeEvent
    public static void renderPreview(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || preview == null) return;
        Minecraft client = Minecraft.getInstance();
        if (preview.level != client.level || System.nanoTime() >= preview.expires) {
            preview = null;
            return;
        }
        var camera = event.getCamera().getPosition();
        var bounds = preview.range.bounds(preview.pos, preview.level).move(-camera.x, -camera.y, -camera.z);
        var buffers = client.renderBuffers().bufferSource();
        var renderType = RenderType.lines();
        LevelRenderer.renderLineBox(event.getPoseStack(), buffers.getBuffer(renderType), bounds,
                1.0F, 0.75F, 0.2F, 1.0F);
        buffers.endBatch(renderType);
    }

    private record Preview(Level level, BlockPos pos, TorchRange range, long expires) {}
}
