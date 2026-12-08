package com.pregnancymod.client;

import com.pregnancymod.entity.ChildEntity;
import com.pregnancymod.network.ChildSongPayload;
import com.pregnancymod.network.UpdateChildPayload;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Меню по ПКМ на ребёнке: имя + кнопка "Следовать за мной / Стоять на месте". */
public class ChildScreen extends Screen {
    private final ChildEntity child;
    private EditBox nameBox;
    private Button followButton;
    private Button songButton;
    private boolean following;

    public ChildScreen(ChildEntity child) {
        super(Component.translatable("screen.pregnancymod.child"));
        this.child = child;
        this.following = child.isFollowing();
    }

    @Override
    protected void init() {
        String currentName = this.nameBox != null
                ? this.nameBox.getValue()
                : (this.child.hasCustomName() ? this.child.getCustomName().getString() : "");

        int cx = this.width / 2;
        int cy = this.height / 2;

        this.nameBox = new EditBox(this.font, cx - 100, cy - 30, 200, 20, Component.translatable("screen.pregnancymod.name"));
        this.nameBox.setMaxLength(32);
        this.nameBox.setHint(Component.translatable("screen.pregnancymod.name_hint"));
        this.nameBox.setValue(currentName);
        this.addRenderableWidget(this.nameBox);
        this.setInitialFocus(this.nameBox);

        this.followButton = this.addRenderableWidget(
                Button.builder(followLabel(), button -> toggleFollow())
                        .bounds(cx - 100, cy, 200, 20)
                        .build());

        this.songButton = this.addRenderableWidget(
                Button.builder(songLabel(), button -> toggleSong())
                        .bounds(cx - 100, cy + 30, 200, 20)
                        .build());

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .bounds(cx - 100, cy + 60, 200, 20)
                        .build());
    }

    private Component followLabel() {
        return Component.translatable(this.following ? "screen.pregnancymod.stay" : "screen.pregnancymod.follow");
    }

    private Component songLabel() {
        return Component.translatable(this.child.isSinging() ? "screen.pregnancymod.sing_stop" : "screen.pregnancymod.sing");
    }

    private void toggleSong() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new ChildSongPayload(this.child.getId(), !this.child.isSinging()));
        }
    }

    private void toggleFollow() {
        this.following = !this.following;
        this.followButton.setMessage(followLabel());
        sendUpdate();
    }

    private void sendUpdate() {
        if (Minecraft.getInstance().getConnection() != null) {
            PacketDistributor.sendToServer(new UpdateChildPayload(this.child.getId(), this.nameBox.getValue(), this.following));
        }
    }

    @Override
    public void tick() {
        if (this.child.isRemoved()) {
            this.onClose();
            return;
        }
        if (this.songButton != null) {
            this.songButton.setMessage(songLabel());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 55, 0xFFFFFF);
    }

    @Override
    public void removed() {
        // имя сохраняется при любом закрытии меню
        if (!this.child.isRemoved()) {
            sendUpdate();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
