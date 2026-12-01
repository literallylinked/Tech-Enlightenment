package dev.techenlightenment.client;

import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.compat.SeasonCompat;
import dev.techenlightenment.compat.TemperatureCompat;
import dev.techenlightenment.menu.ComputerMenu;
import dev.techenlightenment.network.PlayYoutubePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Locale;

public class ComputerScreen extends AbstractContainerScreen<ComputerMenu> {
    private Button powerButton;
    private Button installButton;
    private Button browserButton;
    private Button homeButton;
    private Button playButton;
    private EditBox urlField;
    private boolean browserMode;

    public ComputerScreen(ComputerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 304;
        this.imageHeight = 218;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;

        this.powerButton = this.addRenderableWidget(Button.builder(
                Component.empty(),
                button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, ComputerMenu.BUTTON_POWER)
        ).bounds(x + 231, y + 10, 62, 20).build());

        this.installButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.tech_enlightenment.install_os"),
                button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, ComputerMenu.BUTTON_INSTALL_OS)
        ).bounds(x + 15, y + 152, 112, 20).build());

        this.browserButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.tech_enlightenment.open_browser"),
                button -> {
                    this.browserMode = true;
                    this.updateWidgetStates();
                }
        ).bounds(x + 15, y + 152, 132, 20).build());

        this.homeButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.tech_enlightenment.home"),
                button -> {
                    this.browserMode = false;
                    this.updateWidgetStates();
                }
        ).bounds(x + 15, y + 152, 64, 20).build());

        this.urlField = new EditBox(this.font, x + 15, y + 126, 191, 20, Component.translatable("gui.tech_enlightenment.url"));
        this.urlField.setMaxLength(512);
        this.urlField.setHint(Component.translatable("gui.tech_enlightenment.youtube_url_hint"));
        if (this.minecraft.level != null
                && this.minecraft.level.getBlockEntity(this.menu.getBlockPos()) instanceof ComputerBlockEntity computer) {
            this.urlField.setValue(computer.getVideoUrl());
        }
        this.addRenderableWidget(this.urlField);

        this.playButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.tech_enlightenment.play"),
                button -> PacketDistributor.sendToServer(
                        new PlayYoutubePayload(this.menu.getBlockPos(), this.urlField.getValue())
                )
        ).bounds(x + 212, y + 126, 81, 20).build());

        this.updateWidgetStates();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.updateWidgetStates();
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF20272B);
        graphics.fill(x + 5, y + 5, x + this.imageWidth - 5, y + this.imageHeight - 5, 0xFF0A1115);
        graphics.fill(x + 11, y + 11, x + this.imageWidth - 11, y + this.imageHeight - 34, 0xFF122027);
        graphics.fill(x + 13, y + 13, x + this.imageWidth - 13, y + this.imageHeight - 36, 0xFF071216);

        graphics.drawString(this.font, "FIELD COMPUTER // REV 0.1", x + 16, y + 17, 0xFF9AA8A8, false);
        graphics.drawString(this.font, "POWER: " + (this.menu.isPowered() ? "ON" : "OFF"), x + 16, y + 34,
                this.menu.isPowered() ? 0xFF7DFFB1 : 0xFFFF7777, false);
        var computerPos = this.menu.getBlockPos();
        graphics.drawString(this.font,
                "POS " + computerPos.getX() + ", " + computerPos.getY() + ", " + computerPos.getZ(),
                x + 96, y + 34, 0xFFB9F1EC, false);

        if (!this.menu.isPowered()) {
            graphics.drawString(this.font, "SYSTEM STANDBY", x + 16, y + 61, 0xFF64D9D4, false);
            graphics.drawString(this.font, "Flip the taped switch to begin POST.", x + 16, y + 79, 0xFFCFD9D8, false);
            graphics.drawString(this.font, "BIOS remains available before OS install.", x + 16, y + 94, 0xFFCFD9D8, false);
        } else if (!this.menu.isOsInstalled()) {
            graphics.drawString(this.font, "LAB BIOS // POST COMPLETE", x + 16, y + 48, 0xFF64D9D4, false);
            graphics.drawString(this.font, "Boot device: none", x + 16, y + 67, 0xFFD2D9D8, false);
            graphics.drawString(this.font, "Insert the Cobblestone OS boot tape.", x + 16, y + 84, 0xFFD2D9D8, false);
            graphics.drawString(this.font, "This prototype is held together with tape.", x + 16, y + 101, 0xFFFFC65A, false);
            graphics.drawString(this.font, "FE bridge: active // Create: " + modStatus("create"),
                    x + 16, y + 117, 0xFFCFD9D8, false);
            graphics.drawString(this.font, "Power Grid: " + modStatus("powergrid")
                            + " // Aeronautics: " + modStatus("aeronautics_bundled"),
                    x + 16, y + 131, 0xFFCFD9D8, false);
        } else if (this.browserMode) {
            graphics.drawString(this.font, "COBBLESTONE BROWSER", x + 16, y + 45, 0xFF72E5E3, false);
            graphics.drawString(this.font, "YouTube plays on a nearby WaterFrames display.", x + 16, y + 66, 0xFFCFD9D8, false);
            graphics.drawString(this.font, ModList.get().isLoaded("waterframes")
                    ? "WaterFrames link: available"
                    : "WaterFrames link: mod not found", x + 16, y + 83,
                    ModList.get().isLoaded("waterframes") ? 0xFF7DFFB1 : 0xFFFF7777, false);
            graphics.drawString(this.font, "URL", x + 16, y + 115, 0xFF9AA8A8, false);
        } else {
            graphics.drawString(this.font, "COBBLESTONE OS", x + 16, y + 51, 0xFF72E5E3, false);
            graphics.drawString(this.font, "Browser installed. Ready for a media link.", x + 16, y + 72, 0xFFCFD9D8, false);
            graphics.drawString(this.font, "LAB STATUS", x + 16, y + 98, 0xFFFFC65A, false);
            graphics.drawString(this.font, "Tape patch: secure   Cable harness: improvised", x + 16, y + 114, 0xFFCFD9D8, false);
            graphics.drawString(this.font, "FE bridge: active // Create: " + modStatus("create"),
                    x + 16, y + 128, 0xFFCFD9D8, false);
            graphics.drawString(this.font, "Power Grid: " + modStatus("powergrid")
                            + " // Aeronautics: " + modStatus("aeronautics_bundled"),
                    x + 16, y + 140, 0xFFCFD9D8, false);
        }

        graphics.fill(x + 11, y + this.imageHeight - 43, x + this.imageWidth - 11, y + this.imageHeight - 10, 0xFF192126);
        graphics.drawString(this.font, "TIME " + this.readWorldTime(), x + 16, y + this.imageHeight - 36, 0xFFB9F1EC, false);
        graphics.drawString(this.font, "TEMP " + TemperatureCompat.read(this.minecraft.player), x + 105,
                y + this.imageHeight - 36, 0xFFB9F1EC, false);
        graphics.drawString(this.font, "SEASON " + SeasonCompat.read(this.minecraft.level), x + 16,
                y + this.imageHeight - 22, 0xFFB9F1EC, false);
        graphics.drawString(this.font,
                "FE " + this.menu.getEnergyStored() + "/" + ComputerBlockEntity.ENERGY_CAPACITY,
                x + 190, y + this.imageHeight - 22, 0xFF91A3A7, false);
    }

    private void updateWidgetStates() {
        if (this.powerButton == null) {
            return;
        }
        boolean powered = this.menu.isPowered();
        boolean osInstalled = this.menu.isOsInstalled();
        this.powerButton.setMessage(Component.translatable(
                powered ? "gui.tech_enlightenment.power_off" : "gui.tech_enlightenment.power_on"
        ));
        this.installButton.visible = powered && !osInstalled && !this.browserMode;
        this.installButton.active = powered && !osInstalled;
        this.browserButton.visible = powered && osInstalled && !this.browserMode;
        this.browserButton.active = powered && osInstalled;
        this.homeButton.visible = powered && osInstalled && this.browserMode;
        this.urlField.visible = powered && osInstalled && this.browserMode;
        this.playButton.visible = powered && osInstalled && this.browserMode;
    }

    private String readWorldTime() {
        if (this.minecraft.level == null) {
            return "--:--";
        }
        long ticks = Math.floorMod(this.minecraft.level.getDayTime(), 24_000L);
        long clockTicks = (ticks + 6_000L) % 24_000L;
        int hours = (int) (clockTicks / 1_000L);
        int minutes = (int) ((clockTicks % 1_000L) * 60L / 1_000L);
        return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
    }

    private static String modStatus(String modId) {
        return ModList.get().isLoaded(modId) ? "found" : "not found";
    }
}
