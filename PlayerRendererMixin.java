// Class Display - Kav94
package com.kav94.class_display.mixin;

import com.kav94.class_display.config.DisplaySettings;
import com.kav94.class_display.render.BadgeRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final String LABEL =
            "renderLabelIfPresent(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/text/Text;"
                    + "Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IF)V";
    private static final String RENDER =
            "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;"
                    + "Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    protected PlayerRendererMixin(EntityRendererFactory.Context ctx, PlayerEntityModel<AbstractClientPlayerEntity> model, float shadow) {
        super(ctx, model, shadow);
    }

    // name stays white
    @ModifyVariable(method = LABEL, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Text class_display$whiteName(Text name) {
        if (!DisplaySettings.get().enabled) {
            return name;
        }
        return Text.literal(name.getString()).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF)));
    }

    // other players: badge under the name
    @Inject(method = LABEL, at = @At("TAIL"))
    private void class_display$badgeUnderName(AbstractClientPlayerEntity player, Text name, MatrixStack matrices,
                                              VertexConsumerProvider consumers, int light, float tickDelta, CallbackInfo ci) {
        BadgeRenderer.draw(this.dispatcher, this.getTextRenderer(), player, matrices, consumers, light, tickDelta, BadgeRenderer.ROW_BELOW_NAME);
    }

    // vanilla never draws your own nametag, so this one is for you
    @Inject(method = RENDER, at = @At("TAIL"))
    private void class_display$ownBadge(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices,
                                        VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (player == client.player && DisplaySettings.get().show_own_badge
                && !client.options.getPerspective().isFirstPerson() && client.currentScreen == null) {
            BadgeRenderer.draw(this.dispatcher, this.getTextRenderer(), player, matrices, consumers, light, tickDelta, 0.0f);
        }
    }
}
