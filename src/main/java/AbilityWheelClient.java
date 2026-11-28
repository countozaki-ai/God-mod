package com.countozaki.treeyeeter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = TreeYeeter.MOD_ID, value = Dist.CLIENT)
public final class AbilityWheelClient {
    private static final int TAB_KEY = GLFW.GLFW_KEY_TAB;
    private static final String[] NAMES = {"Grab Tree", "Yeet Tree"};
    private static final String[] DETAILS = {
            "Aim at a log and use the Tree Grabber",
            "Throw the captured tree with the Tree Grabber"
    };

    private static boolean open;
    private static int selected = 0;
    private static int hovered = -1;

    private AbilityWheelClient() {}

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getKey() != TAB_KEY) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;

        if (event.getAction() == GLFW.GLFW_PRESS && !open) {
            open = true;
            hovered = selected;
            minecraft.mouseHandler.releaseMouse();
        } else if (event.getAction() == GLFW.GLFW_RELEASE && open) {
            if (hovered >= 0) selected = hovered;
            open = false;
            if (minecraft.screen == null) minecraft.mouseHandler.grabMouse();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!open) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        GuiGraphics gui = event.getGuiGraphics();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        double mouseX = minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth();
        double mouseY = minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight();
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        hovered = -1;
        if (distance > 30) {
            hovered = dx < 0 ? 0 : 1;
        }

        // Dim the world behind the radial menu.
        gui.fill(0, 0, width, height, 0x66000000);

        int radius = 66;
        int slotSize = 42;
        int[][] positions = {{centerX - radius - slotSize / 2, centerY - slotSize / 2},
                {centerX + radius - slotSize / 2, centerY - slotSize / 2}};

        // Circular wheel ring, drawn as short segments for a clean pixel-style HUD.
        for (int segment = 0; segment < 36; segment++) {
            double angle = Math.PI * 2.0 * segment / 36.0;
            int ringX = centerX + (int) (Math.cos(angle) * 88);
            int ringY = centerY + (int) (Math.sin(angle) * 88);
            gui.fill(ringX - 3, ringY - 3, ringX + 3, ringY + 3, 0xCC465563);
        }
        gui.fill(centerX - 25, centerY - 25, centerX + 25, centerY + 25, 0xEE202A36);
        gui.drawString(minecraft.font, Component.literal("TREE"), centerX - 15, centerY - 4, 0xFFE8F0F5, false);

        for (int i = 0; i < positions.length; i++) {
            int x = positions[i][0];
            int y = positions[i][1];
            boolean active = i == hovered;
            boolean current = i == selected;
            int background = active ? 0xFFB77B35 : current ? 0xFF536B79 : 0xFF252F3A;
            int border = active ? 0xFFFFD28A : current ? 0xFFB7D2DF : 0xFF64717C;
            gui.fill(x - 2, y - 2, x + slotSize + 2, y + slotSize + 2, border);
            gui.fill(x, y, x + slotSize, y + slotSize, background);
            String glyph = i == 0 ? "G" : "Y";
            int glyphWidth = minecraft.font.width(glyph);
            gui.drawString(minecraft.font, glyph, x + (slotSize - glyphWidth) / 2, y + 8, 0xFFFFFFFF, false);
            String number = Integer.toString(i + 1);
            gui.drawString(minecraft.font, number, x + 4, y + 30, 0xFFD8E0E8, false);
        }

        int labelY = centerY + 108;
        String title = hovered >= 0 ? NAMES[hovered] : "Choose an ability";
        String detail = hovered >= 0 ? DETAILS[hovered] : "Move the cursor left or right";
        gui.drawCenteredString(minecraft.font, title, centerX, labelY, 0xFFFFFFFF);
        gui.drawCenteredString(minecraft.font, detail, centerX, labelY + 13, 0xFFD0D8E0);
        gui.drawCenteredString(minecraft.font, "Release TAB to select", centerX, labelY + 29, 0xFFB7C4CE);
    }

    public static int getSelectedAbility() {
        return selected;
    }
}
