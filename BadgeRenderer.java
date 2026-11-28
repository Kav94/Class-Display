// Class Display - Kav94
package com.kav94.class_display.render;

import com.kav94.class_display.book.ClassKey;
import com.kav94.class_display.book.SpellEngineLink;
import com.kav94.class_display.config.DisplaySettings;
import com.kav94.class_display.icon.IconLocator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class BadgeRenderer {
    public static final float ROW_BELOW_NAME = 10.0f;
    public static final int WHITE = 0xFFFFFFFF;

    private static final float ICON_SIZE = 9.0f;
    private static final float GAP = 2.0f;
    private static final int GHOST_TEXT = 0x20FFFFFF;
    private static final int GHOST_ICON_ALPHA = 32;

    private BadgeRenderer() {
    }

    public static void draw(EntityRenderDispatcher dispatcher, TextRenderer font, AbstractClientPlayerEntity player,
                            MatrixStack matrices, VertexConsumerProvider consumers, int light, float tickDelta, float rowY) {
        if (!DisplaySettings.get().enabled) {
            return;
        }
        ItemStack book = SpellEngineLink.equippedBook(player);
        Text title;
        IconLocator.Icon icon;
        if (book == null) {
            title = Text.translatable("class_display.no_class");
            icon = IconLocator.forNoClass();
        } else {
            ClassKey key = ClassKey.of(book);
            title = key.title();
            icon = IconLocator.forClass(key, book);
        }
        if (icon == null) {
            return;
        }

        Vec3d anchor = player.getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, player.getYaw(tickDelta));
        if (anchor == null) {
            anchor = new Vec3d(0.0, player.getHeight(), 0.0);
        }
        matrices.push();
        matrices.translate(anchor.x, anchor.y + 0.5, anchor.z);
        matrices.multiply(dispatcher.getRotation());
        matrices.scale(0.025f, -0.025f, 0.025f);
        Matrix4f pose = matrices.peek().getPositionMatrix();

        Text open = Text.literal("[");
        Text close = Text.literal("]");
        float titleWidth = title == null ? 0.0f : font.getWidth(title);
        float total = font.getWidth(open) + GAP + ICON_SIZE + GAP + titleWidth + font.getWidth(close);
        float openX = -total / 2.0f;
        float iconX = openX + font.getWidth(open) + GAP;
        float titleX = iconX + ICON_SIZE + GAP;
        float closeX = titleX + titleWidth;
        int backdrop = (int) (MinecraftClient.getInstance().options.getTextBackgroundOpacity(0.25f) * 255.0f) << 24;

        // same trick as vanilla nametags: faint copy through walls, solid copy on top
        boolean throughWalls = !player.isSneaky();
        if (throughWalls) {
            pass(font, consumers, pose, light, openX, titleX, closeX, rowY, open, title, close, icon, iconX,
                    TextRenderer.TextLayerType.SEE_THROUGH, GHOST_TEXT, GHOST_ICON_ALPHA, backdrop, true);
            pass(font, consumers, pose, light, openX, titleX, closeX, rowY, open, title, close, icon, iconX,
                    TextRenderer.TextLayerType.NORMAL, WHITE, 255, 0, false);
        } else {
            pass(font, consumers, pose, light, openX, titleX, closeX, rowY, open, title, close, icon, iconX,
                    TextRenderer.TextLayerType.NORMAL, GHOST_TEXT, GHOST_ICON_ALPHA, 0, false);
        }
        matrices.pop();
    }

    private static void pass(TextRenderer font, VertexConsumerProvider consumers, Matrix4f pose, int light,
                             float openX, float titleX, float closeX, float y, Text open, Text title, Text close,
                             IconLocator.Icon icon, float iconX, TextRenderer.TextLayerType layer, int textColor,
                             int iconAlpha, int backdrop, boolean ghost) {
        font.draw(open, openX, y, textColor, false, pose, consumers, layer, backdrop, light);
        if (title != null) {
            font.draw(title, titleX, y, textColor, false, pose, consumers, layer, backdrop, light);
        }
        font.draw(close, closeX, y, textColor, false, pose, consumers, layer, backdrop, light);
        RenderLayer renderLayer = ghost ? RenderLayer.getTextSeeThrough(icon.texture()) : RenderLayer.getText(icon.texture());
        quad(consumers.getBuffer(renderLayer), pose, iconX, y - 0.5f, icon, iconAlpha, light);
    }

    private static void quad(VertexConsumer buffer, Matrix4f pose, float x, float y, IconLocator.Icon icon, int alpha, int light) {
        float x2 = x + ICON_SIZE;
        float y2 = y + ICON_SIZE;
        buffer.vertex(pose, x, y, 0.0f).color(255, 255, 255, alpha).texture(icon.u0(), icon.v0()).light(light);
        buffer.vertex(pose, x, y2, 0.0f).color(255, 255, 255, alpha).texture(icon.u0(), icon.v1()).light(light);
        buffer.vertex(pose, x2, y2, 0.0f).color(255, 255, 255, alpha).texture(icon.u1(), icon.v1()).light(light);
        buffer.vertex(pose, x2, y, 0.0f).color(255, 255, 255, alpha).texture(icon.u1(), icon.v0()).light(light);
    }
}
