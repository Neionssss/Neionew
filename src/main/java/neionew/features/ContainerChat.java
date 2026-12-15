package neionew.features;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

import static ncore.NCore.mc;

public class ContainerChat {

    private String message = "";
    private boolean typing = false;
    private boolean hovered = false;

    public void setTyping(boolean bool) {
        if (typing != bool) typing = bool;
    }

    public boolean getHovered() {
        return hovered;
    }

    public void onRender(GuiGraphicsExtractor ctx, int sw, int sh) {
        int w = 200, h = 20, x = (sw - w) / 2, y = sh - 50;
        int mx = ctx.mouseX(), my = ctx.mouseY();
        hovered = mx >= x && mx <= x + w && my >= y && my <= y + h;
        int color;
        if (typing) {
            color = 0xE01A1A2E;   // deep navy, focused
        } else if (hovered) {
            color = 0xE02E2E3E;   // lighter navy on hover
        } else {
            color = 0xE01E1E1E;   // near-black neutral
        }
        ctx.fill(x, y, x + w, y + h, color);
        ctx.text(mc.font, "Chat", x + (w - mc.font.width("Chat")) / 2 - 1, y - 15, 0xFFCCCCCC);  // light gray

        int right = x + w;
        int bottom = y + h;
        int textW = mc.font.width(message);
        int drawX = x + 5;
        if (textW > w - 10) drawX = right - 5 - textW;
        int drawY = y + 5;

        ctx.enableScissor(x, y, right, bottom);
        ctx.text(mc.font, message, drawX, drawY, 0xFFFFFFFF); // white text in the field

        int caretX = drawX + textW;
        if (typing) ctx.fill(caretX, y + 2, caretX + 1, bottom - 2, 0xFFFFFFFF);

        ctx.disableScissor();
    }

    public void onKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> cir) {
        if (!typing) return;
        int key = input.key();
        switch (key) {
            case InputConstants.KEY_RETURN -> {
                mc.getConnection().sendChat(message);
                resetChat();
            }

            case InputConstants.KEY_SPACE -> message += " ";

            case InputConstants.KEY_ESCAPE -> resetChat();

            case InputConstants.KEY_BACKSPACE -> {
                if (!message.isEmpty()) message = message.substring(0, message.length() - 1);
            }
            default -> {
                if (isPrintable(key)) {
                    char character = getCharacterFromKey(key, input.hasShiftDown());
                    if (character != 0) message += character;
                }
            }
        }
        cir.cancel();
    }


    private char getCharacterFromKey(int key, boolean shift) {
        String keyString = InputConstants.Type.KEYBOARD.getOrCreate(key).getDisplayName().getString();

        if (shift) {
            return switch (key) {
                case 30 -> '!';
                case 31 -> '@';
                case 32 -> '#';
                case 33 -> '$';
                case 34 -> '%';
                case 35 -> '^';
                case 36 -> '&';
                case 37 -> '*';
                case 38 -> '(';
                case 39 -> ')';
                case 45 -> '_';
                case 46 -> '+';
                case 56 -> '?';
                default -> keyString.charAt(0);
            };
        } else return keyString.toLowerCase().charAt(0);
    }


    private boolean isPrintable(int key) {
        // Letters A-Z
        if (key >= InputConstants.KEY_A && key <= InputConstants.KEY_Z) return true;
        // Digits 0-9
        if (key >= InputConstants.KEY_1 && key <= InputConstants.KEY_0) return true;
        // Punctuation: - = [ ] \ ; ' ` , . /
        return key >= InputConstants.KEY_MINUS && key <= InputConstants.KEY_SLASH;
    }

    private void resetChat() {
        message = "";
        typing = false;
    }
}
