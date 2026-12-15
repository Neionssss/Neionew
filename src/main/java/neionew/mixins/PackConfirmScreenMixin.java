package neionew.mixins;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import ncore.NActionButton;
import ncore.NButton;
import neionew.Config;
import neionew.LocationChecker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.print.attribute.standard.MediaSize;
import java.awt.*;
import java.util.List;
import java.util.Objects;

import static ncore.TextUtils.drawWrappedText;

@Mixin(targets = "net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl$PackConfirmScreen")
public abstract class PackConfirmScreenMixin extends ConfirmScreen {

    private NActionButton yesButton;
    private NActionButton noButton;

    public PackConfirmScreenMixin(BooleanConsumer callback, Component title, Component message) {
        super(callback, title, message);
    }

    @Redirect(method = "lambda$new$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private static void redirectSetScreen(Gui instance, Screen newScreen) {}

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(ClientCommonPacketListenerImpl pl, Minecraft mc, Screen parentScreen, List requests, boolean required, Component prompt, CallbackInfo ci) {
        if (Objects.equals(Config.packMode(), "Auto-Accept") && String.valueOf(LocationChecker.connection.getA().getRemoteAddress()).contains("hypixel.net")) callback.accept(true);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor context) {
        if (!Objects.equals(Config.packMode(), "Disabled") || !String.valueOf(LocationChecker.connection.getA().getRemoteAddress()).contains("hypixel.net")) return;
        int baseY = height / 2;
        var conn = LocationChecker.connection;
        yesButton = new NActionButton(width / 2 - 100, baseY, 200, 25, "Auto-Accept", NButton.green, () -> {
            Config.set("Server Pack Mode", "Auto-Accept");
            callback.accept(true);
        });
        noButton = new NActionButton(width / 2 - 100, baseY + 30, 200, 25, "Auto Reject", NButton.red, () -> {
            Config.set("Server Pack Mode", "Auto-Reject");
            conn.getA().send(new ServerboundResourcePackPacket(conn.getB(), ServerboundResourcePackPacket.Action.ACCEPTED));
            conn.getA().send(new ServerboundResourcePackPacket(conn.getB(), ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
        });

        Component message = Component.literal("Select Override Server Resource Pack Mode\n\n").withColor(Color.WHITE.getRGB()).append(Component.literal(" If you use own pack or like null items more, select Auto-Reject, otherwise use Auto-Accept").withColor(Color.CYAN.getRGB()));
        drawWrappedText(context, font, message, width / 2, height / 2 - 30, width - 50);
        yesButton.draw(context);
        noButton.draw(context);
    }

    @Override
    public boolean mouseClicked(final @NotNull MouseButtonEvent event, final boolean doubleClick) {
        yesButton.mouseClicked(event);
        noButton.mouseClicked(event);
        return false;
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent event) {
        return false;
    }
}
