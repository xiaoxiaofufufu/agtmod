package com.example.agtmod.client.mathematician;

import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.network.MathematicianHubActionPacket;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.network.OpenMathematicianHubPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** 右键数学家后的枢纽：进入思维挑战或草稿纸商店 */
public final class MathematicianHubScreen extends Screen {

    private final OpenMathematicianHubPacket packet;

    public MathematicianHubScreen(OpenMathematicianHubPacket packet) {
        super(Component.translatable("agtmod.mathgame.hub.title"));
        this.packet = packet;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;
        this.addRenderableWidget(
                Button.builder(Component.translatable("agtmod.mathgame.hub.game"), b -> ModNetwork.sendMathematicianHubActionToServer(
                                new MathematicianHubActionPacket(packet.mathematicianId(), MathematicianHubActionPacket.ACTION_GAME)))
                        .bounds(cx - 100, cy - 10, 200, 20)
                        .build());
        this.addRenderableWidget(
                Button.builder(Component.translatable("agtmod.mathgame.hub.shop"), b -> ModNetwork.sendMathematicianHubActionToServer(
                                new MathematicianHubActionPacket(packet.mathematicianId(), MathematicianHubActionPacket.ACTION_SHOP)))
                        .bounds(cx - 100, cy + 18, 200, 20)
                        .build());
        super.init();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xE0101010);
        int cx = this.width / 2;
        MathematicianTier tier = MathematicianTier.fromIndex(packet.tierIndex());
        Component tierName = Component.translatable("entity.agtmod.mathematician.tier." + tier.getIndex());
        g.drawCenteredString(this.font, this.title, cx, this.height / 2 - 55, 0xFFFFFF);
        g.drawCenteredString(this.font, tierName, cx, this.height / 2 - 38, 0xCCCCCC);
        g.drawCenteredString(this.font, Component.translatable("agtmod.mathgame.hub.hint_paper"), cx, this.height / 2 - 22, 0xC8C8C8);
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
