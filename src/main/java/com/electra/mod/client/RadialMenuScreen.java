package com.electra.mod.client;

import com.electra.mod.item.RadialMode;
import com.electra.mod.item.RadialModeItem;
import com.electra.mod.network.SetModePayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Menu radial façon Atomic Disassembler : un anneau de cases autour du centre de l'écran.
 * Il reste ouvert tant que la touche est tenue ; relâcher la touche (ou cliquer) valide la case survolée,
 * Échap annule. Le choix part au serveur (SetModePayload), qui change le mode de l'objet.
 */
public class RadialMenuScreen extends Screen {

    private static final float INNER_RADIUS = 34f;
    private static final float OUTER_RADIUS = 92f;
    private static final float ICON_RADIUS = 63f;
    /** Petit espace entre deux cases, en radians. */
    private static final float GAP = 0.025f;
    private static final int ARC_STEPS = 14;

    private static final int COLOR_NORMAL = 0xB0181A1F;
    private static final int COLOR_CURRENT = 0xB05A3A32;
    private static final int COLOR_HOVERED = 0xD0C98273;

    private final InteractionHand hand;
    private final RadialModeItem item;
    private final List<RadialMode> modes;
    private final int current;
    private final KeyMapping openKey;
    private int hovered = -1;

    public RadialMenuScreen(InteractionHand hand, ItemStack stack, KeyMapping openKey) {
        super(Component.empty());
        this.hand = hand;
        this.item = (RadialModeItem) stack.getItem();
        this.modes = item.getModes();
        this.current = item.getMode(stack);
        this.openKey = openKey;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ── Entrées ────────────────────────────────────────────────────────────

    @Override
    public void tick() {
        // La touche a été relâchée : on valide la case survolée
        if (!isOpenKeyHeld()) chooseHoveredAndClose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && hovered >= 0) {
            chooseHoveredAndClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isOpenKeyHeld() {
        long window = minecraft.getWindow().getWindow();
        InputConstants.Key key = openKey.getKey();
        return switch (key.getType()) {
            case MOUSE -> GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
            case KEYSYM -> InputConstants.isKeyDown(window, key.getValue());
            // Touche physique (scancode) : pas de relecture fiable, la case se valide au clic
            default -> true;
        };
    }

    private void chooseHoveredAndClose() {
        if (hovered >= 0 && hovered != current) {
            PacketDistributor.sendToServer(new SetModePayload(hand == InteractionHand.OFF_HAND ? 1 : 0, hovered));
        }
        onClose();
    }

    // ── Affichage ──────────────────────────────────────────────────────────

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0x30000000);

        int cx = width / 2;
        int cy = height / 2;
        int count = modes.size();
        float segment = (float) (Math.PI * 2 / count);

        hovered = findHovered(mouseX - cx, mouseY - cy, segment);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        for (int i = 0; i < count; i++) {
            int color = i == hovered ? COLOR_HOVERED : i == current ? COLOR_CURRENT : COLOR_NORMAL;
            drawSegment(graphics, cx, cy, i * segment, segment, color);
        }
        RenderSystem.enableCull();

        Player player = minecraft.player;
        for (int i = 0; i < count; i++) {
            float angle = i * segment;
            int x = Math.round(cx + ICON_RADIUS * (float) Math.sin(angle));
            int y = Math.round(cy - ICON_RADIUS * (float) Math.cos(angle));
            drawIcon(graphics, modes.get(i), x - 8, y - 8, player);
        }

        // Nom de la case survolée (ou du mode actuel) au centre
        RadialMode shown = modes.get(hovered >= 0 ? hovered : current);
        graphics.drawCenteredString(font, shown.name(), cx, cy - 4, 0xFFFFFFFF);
    }

    /** Case sous le curseur, ou -1 au centre du menu. Le haut du menu est la case 0. */
    private int findHovered(double dx, double dy, float segment) {
        if (Math.sqrt(dx * dx + dy * dy) < INNER_RADIUS) return -1;
        double angle = Math.atan2(dy, dx) + Math.PI / 2;      // 0 en haut, sens horaire
        if (angle < 0) angle += Math.PI * 2;
        return (int) ((angle + segment / 2) / segment) % modes.size();
    }

    /** Une case : un morceau d'anneau centré sur l'angle donné (0 = haut, sens horaire). */
    private static void drawSegment(GuiGraphics graphics, int cx, int cy, float center, float segment, int color) {
        Matrix4f matrix = graphics.pose().last().pose();
        int a = color >>> 24 & 0xFF;
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        float start = center - segment / 2 + GAP;
        float span = segment - 2 * GAP;
        for (int step = 0; step <= ARC_STEPS; step++) {
            float angle = start + span * step / ARC_STEPS;
            float sin = (float) Math.sin(angle);
            float cos = (float) Math.cos(angle);
            buffer.addVertex(matrix, cx + OUTER_RADIUS * sin, cy - OUTER_RADIUS * cos, 0).setColor(r, g, b, a);
            buffer.addVertex(matrix, cx + INNER_RADIUS * sin, cy - INNER_RADIUS * cos, 0).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private void drawIcon(GuiGraphics graphics, RadialMode mode, int x, int y, Player player) {
        ItemStack icon = mode.icon();
        graphics.renderItem(icon, x, y);
        if (!mode.showStock() || player == null) return;
        int stock = countInInventory(player, icon);
        boolean infinite = player.getAbilities().instabuild;
        if (stock == 0 && !infinite) {
            graphics.fill(x, y, x + 16, y + 16, 0xA0000000);   // plus aucun exemplaire : case grisée
        }
        if (!infinite) graphics.renderItemDecorations(font, icon, x, y, String.valueOf(stock));
    }

    private static int countInInventory(Player player, ItemStack wanted) {
        Inventory inventory = player.getInventory();
        int total = 0;
        for (ItemStack stack : inventory.items) if (stack.is(wanted.getItem())) total += stack.getCount();
        for (ItemStack stack : inventory.offhand) if (stack.is(wanted.getItem())) total += stack.getCount();
        return total;
    }
}
