package dev.techenlightenment.client;

import dev.techenlightenment.blockentity.ComputerBlockEntity;
import dev.techenlightenment.compat.SeasonCompat;
import dev.techenlightenment.compat.TemperatureCompat;
import dev.techenlightenment.menu.ComputerMenu;
import dev.techenlightenment.network.ComputerActionPayload;
import dev.techenlightenment.network.OpenUrlPayload;
import dev.techenlightenment.network.SaveNotepadPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ComputerScreen extends AbstractContainerScreen<ComputerMenu> {
    private static final int DEVICE_HEIGHT = 220;
    private static final int SCREEN_X = 13;
    private static final int SCREEN_Y = 13;
    private static final int SCREEN_WIDTH = 278;
    private static final int SCREEN_HEIGHT = 191;

    private final List<Button> desktopButtons = new ArrayList<>();
    private final SnakeGame snake = new SnakeGame();
    private final MinesweeperGame minesweeper = new MinesweeperGame();

    private Page page = Page.BIOS;
    private Button powerButton;
    private Button backButton;
    private Button browserOpenButton;
    private Button youtubeSearchButton;
    private Button openWaterFramesControlsButton;
    private Button noteSaveButton;
    private Button snakeResetButton;
    private Button minesResetButton;
    private Button themeButton;
    private Button pauseButton;
    private Button stopButton;
    private Button volumeUpButton;
    private Button volumeDownButton;
    private EditBox addressField;
    private EditBox noteField;
    private int snakeTick;
    private int loadingTicks;
    private boolean highContrast;
    private String localStatus = "";

    public ComputerScreen(ComputerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 304;
        this.imageHeight = 332;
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

        this.addDesktopButton("Browser", Page.BROWSER, x + 18, y + 56);
        this.addDesktopButton("Snake", Page.SNAKE, x + 108, y + 56);
        this.addDesktopButton("Minesweeper", Page.MINESWEEPER, x + 198, y + 56);
        this.addDesktopButton("Notepad", Page.NOTEPAD, x + 18, y + 91);
        this.addDesktopButton("Store", Page.STORE, x + 108, y + 91);
        this.addDesktopButton("Settings", Page.SETTINGS, x + 198, y + 91);
        this.addDesktopButton("TV Controls", Page.TV_CONTROLS, x + 18, y + 126);

        this.backButton = this.addRenderableWidget(Button.builder(
                Component.literal("Desktop"),
                button -> this.page = Page.DESKTOP
        ).bounds(x + 16, y + 185, 76, 18).build());

        this.addressField = new EditBox(this.font, x + 16, y + 82, 194, 20, Component.literal("Address"));
        this.addressField.setMaxLength(512);
        this.addressField.setHint(Component.literal("Search or enter an HTTPS address"));
        this.addRenderableWidget(this.addressField);
        this.browserOpenButton = this.addRenderableWidget(Button.builder(
                Component.literal("Open"),
                button -> this.openAddress()
        ).bounds(x + 216, y + 82, 78, 20).build());
        this.youtubeSearchButton = this.addRenderableWidget(Button.builder(
                Component.literal("YouTube"),
                button -> {
                    this.addressField.setValue("https://www.youtube.com");
                    this.openAddress();
                }
        ).bounds(x + 16, y + 116, 88, 20).build());
        this.openWaterFramesControlsButton = this.addRenderableWidget(Button.builder(
                Component.literal("Display controls"),
                button -> this.sendDisplayAction("open_controls")
        ).bounds(x + 112, y + 116, 182, 20).build());

        this.noteField = new EditBox(this.font, x + 16, y + 75, 270, 20, Component.literal("Notepad"));
        this.noteField.setMaxLength(2048);
        this.noteField.setHint(Component.literal("Write a note"));
        this.addRenderableWidget(this.noteField);
        this.noteSaveButton = this.addRenderableWidget(Button.builder(
                Component.literal("Save note"),
                button -> this.saveNote()
        ).bounds(x + 16, y + 106, 90, 20).build());

        this.snakeResetButton = this.addRenderableWidget(Button.builder(
                Component.literal("New game"),
                button -> this.snake.reset()
        ).bounds(x + 108, y + 160, 88, 20).build());
        this.minesResetButton = this.addRenderableWidget(Button.builder(
                Component.literal("New board"),
                button -> this.minesweeper.reset()
        ).bounds(x + 108, y + 166, 88, 20).build());

        this.themeButton = this.addRenderableWidget(Button.builder(
                Component.empty(),
                button -> {
                    this.highContrast = !this.highContrast;
                    this.refreshWidgetVisibility();
                }
        ).bounds(x + 16, y + 72, 164, 20).build());

        this.pauseButton = this.addRenderableWidget(Button.builder(
                Component.literal("Pause / resume"),
                button -> this.sendDisplayAction("pause")
        ).bounds(x + 16, y + 75, 90, 20).build());
        this.stopButton = this.addRenderableWidget(Button.builder(
                Component.literal("Stop"),
                button -> this.sendDisplayAction("stop")
        ).bounds(x + 112, y + 75, 80, 20).build());
        this.volumeDownButton = this.addRenderableWidget(Button.builder(
                Component.literal("Volume -"),
                button -> this.sendDisplayAction("volume_down")
        ).bounds(x + 16, y + 108, 90, 20).build());
        this.volumeUpButton = this.addRenderableWidget(Button.builder(
                Component.literal("Volume +"),
                button -> this.sendDisplayAction("volume_up")
        ).bounds(x + 112, y + 108, 90, 20).build());

        ComputerBlockEntity computer = this.getClientComputer();
        if (computer != null) {
            this.addressField.setValue(computer.getVideoUrl());
            this.noteField.setValue(computer.getNotepadText());
        }
        this.refreshWidgetVisibility();
    }

    private void addDesktopButton(String label, Page targetPage, int x, int y) {
        Button button = this.addRenderableWidget(Button.builder(
                Component.literal(label),
                ignored -> this.page = targetPage
        ).bounds(x, y, 82, 24).build());
        this.desktopButtons.add(button);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, "BOOT DRIVE", 210, 224, this.accentColor(), false);
        graphics.drawString(this.font, "PLAYER INVENTORY", 16, 240, this.textColor(), false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.refreshWidgetVisibility();
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        int frame = this.highContrast ? 0xFF373C40 : 0xFF20272B;
        int panel = this.highContrast ? 0xFF101719 : 0xFF071216;
        int accent = this.accentColor();

        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, frame);
        graphics.fill(x + 5, y + 5, x + this.imageWidth - 5, y + DEVICE_HEIGHT - 3, 0xFF0A1115);
        graphics.fill(x + SCREEN_X, y + SCREEN_Y, x + SCREEN_X + SCREEN_WIDTH, y + SCREEN_Y + SCREEN_HEIGHT, panel);
        graphics.fill(x + 5, y + DEVICE_HEIGHT, x + this.imageWidth - 5, y + this.imageHeight - 5, 0xFF141B1F);
        graphics.fill(x + 11, y + DEVICE_HEIGHT + 5, x + this.imageWidth - 11, y + this.imageHeight - 10, 0xFF222B2F);

        graphics.drawString(this.font, "FIELD COMPUTER // COBBLESTONE OS 0.1.1",
                x + 16, y + 17, 0xFF9AA8A8, false);
        graphics.drawString(this.font, "POWER " + (this.menu.isPowered() ? "ON" : "OFF"),
                x + 16, y + 34, this.menu.isPowered() ? 0xFF7DFFB1 : 0xFFFF7777, false);
        BlockPos computerPos = this.menu.getBlockPos();
        graphics.drawString(this.font,
                "POS " + computerPos.getX() + ", " + computerPos.getY() + ", " + computerPos.getZ(),
                x + 96, y + 34, 0xFFB9F1EC, false);

        if (!this.menu.isPowered()) {
            this.drawText(graphics, "SYSTEM STANDBY", x + 16, y + 62, accent);
            this.drawText(graphics, "The taped power switch is off.", x + 16, y + 82, 0xFFCFD9D8);
        } else if (!this.menu.isOsInstalled()) {
            this.drawText(graphics, "LAB BIOS // POST COMPLETE", x + 16, y + 54, accent);
            this.drawText(graphics, "Boot device not found.", x + 16, y + 78, 0xFFD2D9D8);
            this.drawText(graphics, "Insert the Cobblestone OS boot tape in the drive below.", x + 16, y + 96, 0xFFD2D9D8);
            this.drawText(graphics, "The BIOS will install it automatically.", x + 16, y + 114, 0xFFFFC65A);
            this.drawText(graphics, "This prototype is still held together with tape.", x + 16, y + 148, 0xFFCFD9D8);
        } else {
            this.drawOSPage(graphics, x, y);
        }

        graphics.fill(x + 11, y + DEVICE_HEIGHT + 5, x + this.imageWidth - 11, y + DEVICE_HEIGHT + 29, 0xFF192126);
        graphics.drawString(this.font, "DRIVE", x + 222, y + DEVICE_HEIGHT + 11, 0xFF8F9B9D, false);
        graphics.drawString(this.font, this.menu.isOsInstalled() ? "OS installed" : "Insert boot tape",
                x + 222, y + DEVICE_HEIGHT + 35, this.menu.isOsInstalled() ? 0xFF7DFFB1 : 0xFFFFC65A, false);
        graphics.drawString(this.font, "COBBLESTONE OS // " + this.pageLabel(),
                x + 16, y + DEVICE_HEIGHT - 13, 0xFF9AA8A8, false);
    }

    private void drawOSPage(GuiGraphics graphics, int x, int y) {
        switch (this.page) {
            case BIOS -> {
                // The state can briefly still be BIOS during the first client sync.
                this.drawText(graphics, "Starting Cobblestone OS...", x + 16, y + 58, this.accentColor());
            }
            case DESKTOP -> this.drawDesktop(graphics, x, y);
            case BROWSER -> this.drawBrowser(graphics, x, y);
            case SNAKE -> this.drawSnake(graphics, x, y);
            case MINESWEEPER -> this.drawMinesweeper(graphics, x, y);
            case NOTEPAD -> this.drawNotepad(graphics, x, y);
            case STORE -> this.drawStore(graphics, x, y);
            case SETTINGS -> this.drawSettings(graphics, x, y);
            case TV_CONTROLS -> this.drawTvControls(graphics, x, y);
        }
    }

    private void drawDesktop(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "DESKTOP", x + 16, y + 43, this.accentColor());
        this.drawText(graphics, "FE  " + this.menu.getEnergyStored() + " / " + ComputerBlockEntity.ENERGY_CAPACITY,
                x + 16, y + 165, 0xFFB9F1EC);
        int sensorX = x + 126;
        if (TemperatureCompat.isAvailable() && this.minecraft.player != null) {
            this.drawText(graphics, "TEMP " + TemperatureCompat.read(this.minecraft.player), sensorX, y + 165, 0xFFB9F1EC);
            sensorX += 86;
        }
        if (SeasonCompat.isAvailable() && this.minecraft.level != null) {
            this.drawText(graphics, "SEASON " + SeasonCompat.read(this.minecraft.level), sensorX, y + 165, 0xFFB9F1EC);
        }
        this.drawText(graphics, this.readWorldTime(), x + 246, y + 43, 0xFF9AA8A8);
    }

    private void drawBrowser(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "COBBLESTONE WEB", x + 16, y + 47, this.accentColor());
        this.drawText(graphics, "Search YouTube or enter a secure address.", x + 16, y + 63, 0xFFCFD9D8);
        this.drawText(graphics, "Media opens on the connected WaterFrames display.", x + 16, y + 145, 0xFF9AA8A8);
        String status = this.mediaStatus();
        this.drawText(graphics, status, x + 16, y + 166, status.startsWith("Playing") ? 0xFF7DFFB1 : 0xFFFFC65A);
    }

    private void drawSnake(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "SNAKE // SCORE " + this.snake.getScore(), x + 16, y + 45, this.accentColor());
        int boardX = x + 58;
        int boardY = y + 58;
        int cellSize = 9;
        graphics.fill(boardX - 2, boardY - 2, boardX + SnakeGame.WIDTH * cellSize + 2,
                boardY + SnakeGame.HEIGHT * cellSize + 2, 0xFF334248);
        graphics.fill(boardX, boardY, boardX + SnakeGame.WIDTH * cellSize,
                boardY + SnakeGame.HEIGHT * cellSize, 0xFF061014);
        SnakeGame.Cell food = this.snake.getFood();
        if (food != null) {
            graphics.fill(boardX + food.x() * cellSize + 1, boardY + food.y() * cellSize + 1,
                    boardX + (food.x() + 1) * cellSize - 1, boardY + (food.y() + 1) * cellSize - 1, 0xFFFFB347);
        }
        List<SnakeGame.Cell> body = this.snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            SnakeGame.Cell cell = body.get(i);
            int color = i == 0 ? 0xFF65F3D1 : 0xFF249C91;
            graphics.fill(boardX + cell.x() * cellSize + 1, boardY + cell.y() * cellSize + 1,
                    boardX + (cell.x() + 1) * cellSize - 1, boardY + (cell.y() + 1) * cellSize - 1, color);
        }
        this.drawText(graphics, this.snake.isGameOver() ? "Game over - choose New game." : "Arrow keys move the snake.",
                x + 16, y + 148, 0xFFCFD9D8);
    }

    private void drawMinesweeper(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "MINESWEEPER", x + 16, y + 43, this.accentColor());
        this.drawText(graphics, "Left click reveals; right click flags.", x + 16, y + 57, 0xFFCFD9D8);
        int boardX = x + 83;
        int boardY = y + 74;
        int cellSize = 14;
        for (int row = 0; row < MinesweeperGame.HEIGHT; row++) {
            for (int column = 0; column < MinesweeperGame.WIDTH; column++) {
                int left = boardX + column * cellSize;
                int top = boardY + row * cellSize;
                boolean revealed = this.minesweeper.isRevealed(column, row);
                int color = revealed ? 0xFF66757A : 0xFF28373C;
                graphics.fill(left, top, left + cellSize - 1, top + cellSize - 1, color);
                if (this.minesweeper.isFlagged(column, row)) {
                    graphics.drawString(this.font, "F", left + 4, top + 3, 0xFFFFC65A, false);
                } else if (revealed && this.minesweeper.isMine(column, row)) {
                    graphics.drawString(this.font, "*", left + 4, top + 3, 0xFFFF7777, false);
                } else if (revealed && this.minesweeper.neighboringMines(column, row) > 0) {
                    graphics.drawString(this.font, Integer.toString(this.minesweeper.neighboringMines(column, row)),
                            left + 4, top + 3, 0xFFB9F1EC, false);
                } else if (this.minesweeper.isGameOver() && this.minesweeper.isMine(column, row)) {
                    graphics.drawString(this.font, "*", left + 4, top + 3, 0xFFFF7777, false);
                }
            }
        }
        String outcome = this.minesweeper.isWon() ? "Board cleared."
                : this.minesweeper.isGameOver() ? "Mine hit. Start a new board."
                : "Mark every suspected mine with right click.";
        this.drawText(graphics, outcome, x + 104, y + 191, 0xFFCFD9D8);
    }

    private void drawNotepad(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "LAB NOTEPAD", x + 16, y + 46, this.accentColor());
        this.drawText(graphics, "A short note is saved in this computer.", x + 16, y + 130, 0xFFCFD9D8);
        ComputerBlockEntity computer = this.getClientComputer();
        String savedText = computer == null ? "" : computer.getNotepadText();
        this.drawText(graphics, "Saved: " + (savedText.isBlank() ? "(empty)" : savedText), x + 16, y + 151, 0xFF9AA8A8);
        this.drawText(graphics, this.localStatus, x + 16, y + 169, 0xFF7DFFB1);
    }

    private void drawStore(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "COBBLESTONE STORE", x + 16, y + 47, this.accentColor());
        this.drawText(graphics, "Installed with this OS:", x + 16, y + 72, 0xFFCFD9D8);
        this.drawText(graphics, "Web  •  Snake  •  Minesweeper  •  Notepad", x + 16, y + 94, 0xFFB9F1EC);
        this.drawText(graphics, "Settings  •  TV Controls", x + 16, y + 113, 0xFFB9F1EC);
        this.drawText(graphics, "The offline store keeps this test image self-contained.", x + 16, y + 149, 0xFF9AA8A8);
    }

    private void drawSettings(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "SYSTEM SETTINGS", x + 16, y + 47, this.accentColor());
        this.drawText(graphics, "OS version: 0.1.1", x + 16, y + 111, 0xFFCFD9D8);
        this.drawText(graphics, "This computer stores notes and its media address locally.", x + 16, y + 133, 0xFF9AA8A8);
        this.drawText(graphics, "Environmental readouts appear on the desktop only when available.", x + 16, y + 151, 0xFF9AA8A8);
    }

    private void drawTvControls(GuiGraphics graphics, int x, int y) {
        this.drawText(graphics, "DISPLAY REMOTE", x + 16, y + 47, this.accentColor());
        this.drawText(graphics, this.mediaStatus(), x + 16, y + 149, 0xFFB9F1EC);
        this.drawText(graphics, "Controls use the nearest connected WaterFrames display.", x + 16, y + 168, 0xFF9AA8A8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.page == Page.MINESWEEPER) {
            int boardX = this.leftPos + 83;
            int boardY = this.topPos + 74;
            int cellSize = 14;
            int relativeX = (int) mouseX - boardX;
            int relativeY = (int) mouseY - boardY;
            int column = relativeX / cellSize;
            int row = relativeY / cellSize;
            if (relativeX >= 0 && relativeY >= 0
                    && column < MinesweeperGame.WIDTH && row < MinesweeperGame.HEIGHT) {
                if (button == 1) {
                    this.minesweeper.toggleFlag(column, row);
                } else if (button == 0) {
                    this.minesweeper.reveal(column, row);
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.page == Page.SNAKE) {
            if (keyCode == 263) {
                this.snake.turn(-1, 0);
                return true;
            }
            if (keyCode == 262) {
                this.snake.turn(1, 0);
                return true;
            }
            if (keyCode == 265) {
                this.snake.turn(0, -1);
                return true;
            }
            if (keyCode == 264) {
                this.snake.turn(0, 1);
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.loadingTicks > 0) {
            this.loadingTicks--;
        }
        if (this.page == Page.SNAKE && this.menu.isPowered()) {
            this.snakeTick++;
            if (this.snakeTick >= 6) {
                this.snakeTick = 0;
                this.snake.tick();
            }
        }
    }

    private void refreshWidgetVisibility() {
        if (this.powerButton == null) {
            return;
        }
        boolean powered = this.menu.isPowered();
        boolean installed = this.menu.isOsInstalled();
        if (!powered || !installed) {
            this.page = Page.BIOS;
        } else if (this.page == Page.BIOS) {
            this.page = Page.DESKTOP;
        }

        boolean desktop = powered && installed && this.page == Page.DESKTOP;
        for (Button button : this.desktopButtons) {
            button.visible = desktop;
        }
        this.backButton.visible = powered && installed && this.page != Page.DESKTOP;
        this.addressField.visible = powered && installed && this.page == Page.BROWSER;
        this.browserOpenButton.visible = powered && installed && this.page == Page.BROWSER;
        this.youtubeSearchButton.visible = powered && installed && this.page == Page.BROWSER;
        this.openWaterFramesControlsButton.visible = powered && installed
                && (this.page == Page.BROWSER || this.page == Page.TV_CONTROLS);
        this.noteField.visible = powered && installed && this.page == Page.NOTEPAD;
        this.noteSaveButton.visible = powered && installed && this.page == Page.NOTEPAD;
        this.snakeResetButton.visible = powered && installed && this.page == Page.SNAKE;
        this.minesResetButton.visible = powered && installed && this.page == Page.MINESWEEPER;
        this.themeButton.visible = powered && installed && this.page == Page.SETTINGS;
        this.pauseButton.visible = powered && installed && this.page == Page.TV_CONTROLS;
        this.stopButton.visible = powered && installed && this.page == Page.TV_CONTROLS;
        this.volumeDownButton.visible = powered && installed && this.page == Page.TV_CONTROLS;
        this.volumeUpButton.visible = powered && installed && this.page == Page.TV_CONTROLS;
        this.themeButton.setMessage(Component.literal(this.highContrast ? "Theme: high contrast" : "Theme: lab"));
    }

    private void openAddress() {
        String address = this.addressField.getValue().trim();
        if (address.isBlank()) {
            this.localStatus = "Type a search or HTTPS address.";
            this.loadingTicks = 0;
            return;
        }
        String target = normalizeAddress(address);
        this.localStatus = "Loading video...";
        this.loadingTicks = 50;
        PacketDistributor.sendToServer(new OpenUrlPayload(this.menu.getBlockPos(), target));
    }

    private static String normalizeAddress(String address) {
        if (address.contains("://")) {
            return address;
        }
        if (!address.contains(" ") && address.contains(".")) {
            return "https://" + address;
        }
        return "https://www.youtube.com/results?search_query="
                + URLEncoder.encode(address, StandardCharsets.UTF_8);
    }

    private void sendDisplayAction(String action) {
        PacketDistributor.sendToServer(new ComputerActionPayload(this.menu.getBlockPos(), action));
        this.localStatus = "Sending display command...";
    }

    private void saveNote() {
        PacketDistributor.sendToServer(new SaveNotepadPayload(this.menu.getBlockPos(), this.noteField.getValue()));
        this.localStatus = "Saving note...";
    }

    private void drawText(GuiGraphics graphics, String text, int x, int y, int color) {
        if (text == null || text.isBlank()) {
            return;
        }
        String clipped = this.font.plainSubstrByWidth(text, Math.max(1, this.imageWidth - 32));
        graphics.drawString(this.font, clipped, x, y, color, false);
    }

    private String mediaStatus() {
        if (this.loadingTicks > 0) {
            return "Loading video...";
        }
        ComputerBlockEntity computer = this.getClientComputer();
        if (computer == null || computer.getMediaStatus().isBlank()) {
            return "Ready for a media link.";
        }
        return computer.getMediaStatus();
    }

    private ComputerBlockEntity getClientComputer() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        return this.minecraft.level.getBlockEntity(this.menu.getBlockPos()) instanceof ComputerBlockEntity computer
                ? computer
                : null;
    }

    private String pageLabel() {
        return switch (this.page) {
            case BIOS -> "BIOS";
            case DESKTOP -> "DESKTOP";
            case BROWSER -> "WEB";
            case SNAKE -> "SNAKE";
            case MINESWEEPER -> "MINESWEEPER";
            case NOTEPAD -> "NOTEPAD";
            case STORE -> "STORE";
            case SETTINGS -> "SETTINGS";
            case TV_CONTROLS -> "TV CONTROL";
        };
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

    private int textColor() {
        return this.highContrast ? 0xFFFFFFFF : 0xFFCFD9D8;
    }

    private int accentColor() {
        return this.highContrast ? 0xFFFFE26C : 0xFF72E5E3;
    }

    private enum Page {
        BIOS,
        DESKTOP,
        BROWSER,
        SNAKE,
        MINESWEEPER,
        NOTEPAD,
        STORE,
        SETTINGS,
        TV_CONTROLS
    }
}
