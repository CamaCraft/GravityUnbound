package net.camacraft.gravityunbound.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import net.camacraft.gravityunbound.capabilities.GravityCapabilityImpl;
import net.camacraft.gravityunbound.config.GravityConfig;
import net.camacraft.gravityunbound.core.GravityCoreBlockEntity;
import net.camacraft.gravityunbound.network.GravityNetwork;
import net.camacraft.gravityunbound.network.UpdateGravityBlockSettingsPacket;
import net.camacraft.gravityunbound.network.UpdateGravityBlockSettingsPacket.TargetType;
import net.camacraft.gravityunbound.normalizer.GravityNormalizerBlockEntity;
import net.camacraft.gravityunbound.plating.GravityPlatingBlockEntity;
import net.camacraft.gravityunbound.util.FieldTargets;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Settings dialog for the three gravity field blocks (plating side, core,
 * normalizer). No container/menu involved — like the sign edit screen it is a
 * pure client dialog; Apply sends {@link UpdateGravityBlockSettingsPacket} to
 * the server, Cancel just closes. Initial values come from the CLIENT-side
 * block entity at the position (which carries authoritative data via the
 * update tag).
 *
 * Layout: widgets are grouped into labeled SECTIONS (small gray header +
 * separator line) — "Field" (direction/force, size, falloff), "Gravity"
 * (acceleration + presets, surface snap), "Visuals", "Affects" (everything
 * the field acts on: players, mobs, objects, particles, fluids and — for
 * plating and cores — ships; green = on, red = off) — with the action row
 * at the bottom. Where the width allows, Field and Gravity are the left
 * column and Visuals and Affects the right; what doesn't fit the screen's
 * height scrolls (the mouse wheel) under the action row, which always shows
 * (2.0.0.11). "Copy to Connected Plates" (plating
 * only) applies the on-screen values to the whole connected plate group
 * IMMEDIATELY without closing, and briefly shows "Copied!".
 */
public class GravityBlockSettingsScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int WIDGET_WIDTH = 260;
    private static final int WIDGET_HEIGHT = 20;
    private static final int SECTION_GAP = 14;
    private static final int FEEDBACK_TICKS = 40;
    /** Room kept free at the screen's sides, between the columns, and the narrowest column of two. */
    private static final int MARGIN = 8;
    private static final int COLUMN_GAP = 12;
    private static final int MIN_COLUMN = 220;
    /** The content's top (the title is drawn at 12) and the room kept under the action row. */
    private static final int TOP = 26;
    private static final int BOTTOM_MARGIN = 6;

    /** Accel presets: {lang key, value}. Row of four, 62px each. */
    private static final Object[][] ACCEL_PRESETS = {
        {"gravity_changer.gui.preset.overworld", 0.08},
        {"gravity_changer.gui.preset.moon", 0.0133},
        {"gravity_changer.gui.preset.zero_g", 0.0},
        {"gravity_changer.gui.preset.jupiter", 0.2},
    };

    private final TargetType type;
    private final BlockPos pos;
    @Nullable
    private final Direction plateSide;

    // working values (kept on the screen so a window resize, which rebuilds
    // the widgets, does not lose the user's edits)
    private boolean attracting = true;
    private int rangeValue = 1;
    private boolean gradualFalloff = false;
    private boolean surfaceSnap = true;
    private boolean affectsShips = true;
    private boolean showParticles = false;
    private int targets = FieldTargets.ALL;
    private boolean replacesGravity = true;
    private Direction localDown = Direction.DOWN;
    private double initialAccel = GravityCapabilityImpl.BASE_GRAVITY_ACCEL;
    private String accelText;

    @Nullable
    private EditBox accelBox;
    private int accelLabelX;

    // section headers drawn in render(), at content rows; rebuilt on every init (resize-safe)
    private record SectionHeader(Component label, int x, int width, int y) {}
    private final List<SectionHeader> sectionHeaders = new ArrayList<>();
    private int actionSeparatorY = -1;
    private int actionLeft;
    private int actionRight;

    // the content above the action row: its widgets at their content rows, where it starts on the screen, the
    // part of the screen it is shown in, and how far it is scrolled (0 when it fits; kept across a resize)
    private record Scrolled(AbstractWidget widget, int contentY) {}
    private final List<Scrolled> scrolled = new ArrayList<>();
    private int contentTop;
    private int viewTop;
    private int viewBottom;
    private int scroll;
    private int maxScroll;
    private int scrollBarX;

    // "Copied!" feedback countdown for the copy-to-connected button
    private int connectedFeedbackTicks = 0;
    @Nullable
    private Button connectedButton;

    public GravityBlockSettingsScreen(TargetType type, BlockPos pos, @Nullable Direction plateSide) {
        super(titleFor(pos));
        this.type = type;
        this.pos = pos;
        this.plateSide = plateSide;
        readInitialValues();
        this.accelText = String.format(Locale.ROOT, "%.4f", initialAccel);
    }

    private static Component titleFor(BlockPos pos) {
        Level level = Minecraft.getInstance().level;
        return level != null ? level.getBlockState(pos).getBlock().getName() : Component.empty();
    }

    private void readInitialValues() {
        switch (type) {
            case PLATING -> rangeValue = 1;
            case CORE -> rangeValue = GravityConfig.gravityCoreDefaultRange.get();
            case NORMALIZER -> rangeValue = GravityConfig.normalizerDefaultRange.get();
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);

        switch (type) {
            case PLATING -> {
                if (blockEntity instanceof GravityPlatingBlockEntity be && plateSide != null) {
                    GravityPlatingBlockEntity.SideData side = be.getSideData(plateSide);
                    if (side != null) {
                        attracting = side.isAttracting;
                        rangeValue = side.level;
                        gradualFalloff = side.gradualFalloff;
                        surfaceSnap = side.surfaceSnap;
                        showParticles = side.showParticles;
                        affectsShips = side.affectsShips;
                        targets = side.targets;
                        replacesGravity = side.replacesGravity;
                        initialAccel = side.gravityAccel;
                    }
                }
            }
            case CORE -> {
                if (blockEntity instanceof GravityCoreBlockEntity be) {
                    attracting = be.isAttracting();
                    rangeValue = be.getRange();
                    gradualFalloff = be.isGradualFalloff();
                    surfaceSnap = be.isSurfaceSnap();
                    affectsShips = be.isAffectsShips();
                    showParticles = be.isShowParticles();
                    targets = be.getTargets();
                    replacesGravity = be.isReplacesGravity();
                    initialAccel = be.getGravityAccel();
                }
            }
            case NORMALIZER -> {
                if (blockEntity instanceof GravityNormalizerBlockEntity be) {
                    localDown = be.getLocalDown();
                    rangeValue = be.getRange();
                    showParticles = be.isShowParticles();
                    targets = be.getTargets();
                    replacesGravity = be.isReplacesGravity();
                    initialAccel = be.getGravityAccel();
                }
            }
        }
    }

    @Override
    protected void init() {
        sectionHeaders.clear();
        scrolled.clear();
        connectedButton = null;
        accelBox = null;

        // Columns (2.0.0.11): one column of nine rows and four section headers was 276 GUI pixels tall, so at the GUI
        // of a 3440 by 1440 screen (574 by 240) and of 1920 by 1080 (480 by 270) the bottom rows and the Apply and
        // Cancel buttons were off the screen. Where the width allows the four sections go into two columns, split so
        // the taller column is as short as it can be; a pair of buttons whose labels don't fit side by side takes a
        // row each; and whatever still doesn't fit the height scrolls under the action row, which always shows.
        int available = this.width - 2 * MARGIN;
        boolean twoColumns = available >= 2 * MIN_COLUMN + COLUMN_GAP;
        int columnWidth = Math.max(120, twoColumns ? Math.min(WIDGET_WIDTH, (available - COLUMN_GAP) / 2)
            : Math.min(WIDGET_WIDTH, available));
        int totalWidth = twoColumns ? 2 * columnWidth + COLUMN_GAP : columnWidth;
        int leftX = this.width / 2 - totalWidth / 2;
        int rightX = twoColumns ? leftX + columnWidth + COLUMN_GAP : leftX;
        int half = (columnWidth - 4) / 2;

        // Each section is built at x 0 and from its own top (y 0); they are put in their columns below.
        // ---- Field section ----
        Section field = section("gravity_changer.gui.section.field");
        int y = SECTION_GAP;
        if (type == TargetType.NORMALIZER) {
            field.add(CycleButton.<Direction>builder(
                    dir -> Component.translatable("direction." + dir.getName()))
                .withValues(Direction.values())
                .withInitialValue(localDown)
                .create(0, y, columnWidth, WIDGET_HEIGHT,
                    Component.translatable("gravity_changer.gui.local_down"),
                    (button, value) -> localDown = value));
            y += ROW_HEIGHT;
        }
        else {
            // Force | Falloff share one row where both labels fit
            boolean pair = fits(half,
                labelled("gravity_changer.gui.force", "gravity_changer.plate.force.attract"),
                labelled("gravity_changer.gui.force", "gravity_changer.plate.force.repulse"),
                labelled("gravity_changer.gui.falloff", "gravity_changer.gui.falloff.gradual"),
                labelled("gravity_changer.gui.falloff", "gravity_changer.gui.falloff.full"));
            int w = pair ? half : columnWidth;
            field.add(CycleButton.<Boolean>builder(
                    value -> Component.translatable(value
                        ? "gravity_changer.plate.force.attract"
                        : "gravity_changer.plate.force.repulse"))
                .withValues(Boolean.TRUE, Boolean.FALSE)
                .withInitialValue(attracting)
                .create(0, y, w, WIDGET_HEIGHT,
                    Component.translatable("gravity_changer.gui.force"),
                    (button, value) -> attracting = value));
            if (!pair) {
                y += ROW_HEIGHT;
            }
            field.add(CycleButton.<Boolean>builder(
                    value -> Component.translatable(value
                        ? "gravity_changer.gui.falloff.gradual"
                        : "gravity_changer.gui.falloff.full"))
                .withValues(Boolean.FALSE, Boolean.TRUE)
                .withInitialValue(gradualFalloff)
                .create(pair ? half + 4 : 0, y, w, WIDGET_HEIGHT,
                    Component.translatable("gravity_changer.gui.falloff"),
                    (button, value) -> gradualFalloff = value));
            y += ROW_HEIGHT;
        }

        String sliderKey = switch (type) {
            case PLATING -> "gravity_changer.gui.level";
            case CORE -> "gravity_changer.gui.range";
            case NORMALIZER -> "gravity_changer.gui.zone_size";
        };
        int maxRange = switch (type) {
            case PLATING -> GravityConfig.platingMaxLevel.get();
            case CORE -> GravityConfig.gravityCoreMaxRange.get();
            case NORMALIZER -> GravityConfig.normalizerMaxRange.get();
        };
        rangeValue = Mth.clamp(rangeValue, 1, maxRange);
        field.add(new IntSlider(0, y, columnWidth, sliderKey, 1, maxRange, rangeValue));
        y += ROW_HEIGHT;
        field.height = y;

        // ---- Gravity section ----
        Section gravity = section("gravity_changer.gui.section.gravity");
        y = SECTION_GAP;

        // acceleration: label left, numeric edit box right
        Component accelLabel = Component.translatable("gravity_changer.gui.gravity_accel");
        int boxX = Math.min(Math.max(150, this.font.width(accelLabel) + 8), columnWidth - 50);
        EditBox box = new EditBox(this.font, boxX, y, columnWidth - boxX, WIDGET_HEIGHT, accelLabel);
        box.setValue(accelText);
        box.setFilter(s -> s.isEmpty() || s.matches("[0-9]*\\.?[0-9]*"));
        box.setResponder(s -> accelText = s);
        accelBox = box;
        gravity.add(box);
        y += ROW_HEIGHT;

        // presets: four in a row where their names fit, else two rows of two
        int perRow = fits((columnWidth - 3 * 4) / 4, presetLabels()) ? 4 : 2;
        int presetWidth = (columnWidth - (perRow - 1) * 4) / perRow;
        for (int i = 0; i < ACCEL_PRESETS.length; i++) {
            String key = (String) ACCEL_PRESETS[i][0];
            double value = (Double) ACCEL_PRESETS[i][1];
            gravity.add(Button.builder(Component.translatable(key), b -> {
                    if (accelBox != null) {
                        accelBox.setValue(String.format(Locale.ROOT, "%.4f", value));
                    }
                })
                .bounds((i % perRow) * (presetWidth + 4), y + (i / perRow) * ROW_HEIGHT, presetWidth, WIDGET_HEIGHT).build());
        }
        y += ((ACCEL_PRESETS.length + perRow - 1) / perRow) * ROW_HEIGHT;

        // World Gravity (replace / blend) — beside Surface Snapping for
        // plating and cores where both labels fit, alone on its row otherwise
        CycleButton.Builder<Boolean> worldGravity = CycleButton.<Boolean>builder(
                value -> Component.translatable(value
                    ? "gravity_changer.gui.world_gravity.replace"
                    : "gravity_changer.gui.world_gravity.blend"))
            .withValues(Boolean.TRUE, Boolean.FALSE)
            .withInitialValue(replacesGravity)
            .withTooltip(value -> Tooltip.create(Component.translatable(value
                ? "gravity_changer.gui.world_gravity.replace.tooltip"
                : "gravity_changer.gui.world_gravity.blend.tooltip")));
        if (type != TargetType.NORMALIZER) {
            boolean pair = fits(half,
                labelled("gravity_changer.gui.surface_snap", "options.on"),
                labelled("gravity_changer.gui.surface_snap", "options.off"),
                labelled("gravity_changer.gui.world_gravity", "gravity_changer.gui.world_gravity.replace"),
                labelled("gravity_changer.gui.world_gravity", "gravity_changer.gui.world_gravity.blend"));
            int w = pair ? half : columnWidth;
            gravity.add(CycleButton.onOffBuilder(surfaceSnap)
                .create(0, y, w, WIDGET_HEIGHT,
                    Component.translatable("gravity_changer.gui.surface_snap"),
                    (button, value) -> surfaceSnap = value));
            if (!pair) {
                y += ROW_HEIGHT;
            }
            gravity.add(worldGravity.create(pair ? half + 4 : 0, y, w, WIDGET_HEIGHT,
                Component.translatable("gravity_changer.gui.world_gravity"),
                (button, value) -> replacesGravity = value));
        }
        else {
            gravity.add(worldGravity.create(0, y, columnWidth, WIDGET_HEIGHT,
                Component.translatable("gravity_changer.gui.world_gravity"),
                (button, value) -> replacesGravity = value));
        }
        y += ROW_HEIGHT;
        gravity.height = y;

        // ---- Visuals section ----
        Section visuals = section("gravity_changer.gui.section.visuals");
        y = SECTION_GAP;
        visuals.add(CycleButton.onOffBuilder(showParticles)
            .create(0, y, columnWidth, WIDGET_HEIGHT,
                Component.translatable("gravity_changer.gui.field_visual"),
                (button, value) -> showParticles = value));
        y += ROW_HEIGHT;
        visuals.height = y;

        // ---- Affects section: everything the field acts on, one place
        // (green on / red off) — ships included for plating and cores ----
        Section affects = section("gravity_changer.gui.section.targets");
        y = SECTION_GAP;
        int thirdWidth = (columnWidth - 2 * 4) / 3;
        affects.add(targetToggle(0, y, thirdWidth, FieldTargets.PLAYERS, "players"));
        affects.add(targetToggle(thirdWidth + 4, y, thirdWidth, FieldTargets.MOBS, "mobs"));
        affects.add(targetToggle(2 * (thirdWidth + 4), y, thirdWidth, FieldTargets.OBJECTS, "objects"));
        y += ROW_HEIGHT;
        if (type != TargetType.NORMALIZER) {
            affects.add(targetToggle(0, y, thirdWidth, FieldTargets.PARTICLES, "particles"));
            affects.add(targetToggle(thirdWidth + 4, y, thirdWidth, FieldTargets.FLUIDS, "fluids"));
            affects.add(shipsToggle(2 * (thirdWidth + 4), y, thirdWidth));
        }
        else {
            affects.add(targetToggle(0, y, half, FieldTargets.PARTICLES, "particles"));
            affects.add(targetToggle(half + 4, y, half, FieldTargets.FLUIDS, "fluids"));
        }
        y += ROW_HEIGHT;
        affects.height = y;

        // ---- the columns: in reading order, Field and Gravity left and Visuals and Affects right, unless
        // Gravity alone on the right makes the taller column shorter ----
        int contentHeight;
        if (twoColumns) {
            int byPairs = Math.max(field.height + gravity.height, visuals.height + affects.height);
            int gravityAlone = Math.max(field.height + visuals.height + affects.height, gravity.height);
            if (byPairs <= gravityAlone) {
                contentHeight = Math.max(column(leftX, field, gravity), column(rightX, visuals, affects));
            }
            else {
                contentHeight = Math.max(column(leftX, field, visuals, affects), column(rightX, gravity));
            }
        }
        else {
            contentHeight = column(leftX, field, gravity, visuals, affects);
        }

        // ---- where the content goes: centred when it fits, else scrolled under the action row ----
        int actionBlock = 8 + WIDGET_HEIGHT;
        int room = this.height - TOP - BOTTOM_MARGIN - actionBlock;
        if (contentHeight <= room) {
            contentTop = Math.max(TOP, (this.height - contentHeight - actionBlock) / 2);
            viewTop = contentTop;
            viewBottom = contentTop + contentHeight;
            maxScroll = 0;
        }
        else {
            contentTop = TOP;
            viewTop = TOP;
            viewBottom = Math.max(TOP + ROW_HEIGHT, this.height - BOTTOM_MARGIN - actionBlock);
            maxScroll = Math.max(0, contentHeight - (viewBottom - viewTop));
        }
        scroll = Mth.clamp(scroll, 0, maxScroll);
        scrollBarX = leftX + totalWidth + 4;

        // ---- action row: below the content, always on the screen ----
        actionSeparatorY = viewBottom + 2;
        int actionY = viewBottom + 8;
        int actionWidth = Math.min(totalWidth, WIDGET_WIDTH);
        int ax = this.width / 2 - actionWidth / 2;
        actionLeft = ax;
        actionRight = ax + actionWidth;
        if (type == TargetType.PLATING) {
            // Copy to Connected Plates applies IMMEDIATELY (screen stays open)
            int small = 51;
            int connectedWidth = actionWidth - 2 * (small + 4);
            connectedButton = Button.builder(connectedLabel(), button -> {
                    send(true);
                    connectedFeedbackTicks = FEEDBACK_TICKS;
                    button.setMessage(Component.translatable("gravity_changer.gui.apply_connected.applied"));
                })
                .bounds(ax, actionY, connectedWidth, WIDGET_HEIGHT).build();
            addRenderableWidget(connectedButton);
            addRenderableWidget(Button.builder(
                    Component.translatable("gravity_changer.gui.apply"), button -> sendAndClose())
                .bounds(ax + connectedWidth + 4, actionY, small, WIDGET_HEIGHT).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(ax + connectedWidth + small + 8, actionY, small, WIDGET_HEIGHT).build());
        }
        else {
            int actionHalf = (actionWidth - 4) / 2;
            addRenderableWidget(Button.builder(
                    Component.translatable("gravity_changer.gui.apply"), button -> sendAndClose())
                .bounds(ax, actionY, actionHalf, WIDGET_HEIGHT).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(ax + actionHalf + 4, actionY, actionHalf, WIDGET_HEIGHT).build());
        }
        place();
    }

    /** One section as built: its header, its widgets at x and y from the section's own corner, and its height. */
    private final class Section {
        final Component label;
        final List<AbstractWidget> widgets = new ArrayList<>();
        int height;

        Section(Component label) {
            this.label = label;
        }

        <T extends AbstractWidget> T add(T widget) {
            addRenderableWidget(widget);
            widgets.add(widget);
            return widget;
        }
    }

    private Section section(String key) {
        return new Section(Component.translatable(key));
    }

    /**
     * Puts {@code sections} one under the other in the column at {@code x}, from content row 0, and answers the
     * column's height: each widget's x is set, its content row is recorded for {@link #place()}.
     */
    private int column(int x, Section... sections) {
        int y = 0;
        for (Section section : sections) {
            sectionHeaders.add(new SectionHeader(section.label, x, columnWidthOf(section), y));
            for (AbstractWidget widget : section.widgets) {
                scrolled.add(new Scrolled(widget, y + widget.getY()));
                widget.setX(x + widget.getX());
                if (widget == accelBox) {
                    accelLabelX = x;
                }
            }
            y += section.height;
        }
        return y;
    }

    /** A section's width: its widest row's right edge (every section has a full-width row). */
    private static int columnWidthOf(Section section) {
        int right = 0;
        for (AbstractWidget widget : section.widgets) {
            right = Math.max(right, widget.getX() + widget.getWidth());
        }
        return right;
    }

    /** Puts every content widget at its place for the scroll; one not wholly in view is hidden (and takes no clicks). */
    private void place() {
        for (Scrolled s : scrolled) {
            int y = contentTop + s.contentY() - scroll;
            s.widget().setY(y);
            s.widget().visible = y >= viewTop && y + s.widget().getHeight() <= viewBottom;
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (maxScroll > 0 && delta != 0) {
            scroll = Mth.clamp(scroll - (int) Math.round(delta * ROW_HEIGHT), 0, maxScroll);
            place();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    /** Whether every one of {@code labels} fits on a button {@code width} wide (8 pixels of padding). */
    private boolean fits(int width, Component... labels) {
        for (Component label : labels) {
            if (this.font.width(label) + 8 > width) {
                return false;
            }
        }
        return true;
    }

    /** A cycle button's message, "Label: Value", as the game writes it. */
    private static Component labelled(String labelKey, String valueKey) {
        return net.minecraft.network.chat.CommonComponents.optionNameValue(
            Component.translatable(labelKey), Component.translatable(valueKey));
    }

    private static Component[] presetLabels() {
        Component[] labels = new Component[ACCEL_PRESETS.length];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = Component.translatable((String) ACCEL_PRESETS[i][0]);
        }
        return labels;
    }

    /** One target-category toggle: flips a bit of {@link #targets}. */
    private Button targetToggle(int x, int y, int width, int bit, String name) {
        Button button = Button.builder(targetLabel(bit, name), b -> {
                targets ^= bit;
                b.setMessage(targetLabel(bit, name));
            })
            .bounds(x, y, width, WIDGET_HEIGHT).build();
        button.setTooltip(Tooltip.create(Component.translatable("gravity_changer.gui.target." + name + ".tooltip")));
        return button;
    }

    private Component targetLabel(int bit, String name) {
        boolean on = (targets & bit) != 0;
        return Component.translatable("gravity_changer.gui.target." + name)
            .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    /**
     * The ships toggle lives in the Affects section with the same look as
     * the category toggles, but drives its own flag: ships are a per-block
     * (plating: per-side) setting rather than a target-mask bit.
     */
    private Button shipsToggle(int x, int y, int width) {
        Button button = Button.builder(shipsLabel(), b -> {
                affectsShips = !affectsShips;
                b.setMessage(shipsLabel());
            })
            .bounds(x, y, width, WIDGET_HEIGHT).build();
        button.setTooltip(Tooltip.create(Component.translatable("gravity_changer.gui.target.ships.tooltip")));
        return button;
    }

    private Component shipsLabel() {
        return Component.translatable("gravity_changer.gui.target.ships")
            .withStyle(affectsShips ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private Component connectedLabel() {
        return connectedFeedbackTicks > 0
            ? Component.translatable("gravity_changer.gui.apply_connected.applied")
            : Component.translatable("gravity_changer.gui.apply_connected");
    }

    private void sendAndClose() {
        send(false);
        onClose();
    }

    /** Builds the payload from the current on-screen values and sends it. */
    private void send(boolean applyToConnected) {
        double accel = parseAccel();
        CompoundTag tag = new CompoundTag();
        switch (type) {
            case PLATING -> {
                tag.putString("side", (plateSide != null ? plateSide : Direction.DOWN).getName());
                tag.putInt("level", rangeValue);
                tag.putBoolean("isAttracting", attracting);
                tag.putBoolean("gradualFalloff", gradualFalloff);
                tag.putDouble("gravityAccel", accel);
                tag.putBoolean("surfaceSnap", surfaceSnap);
                tag.putBoolean("showParticles", showParticles);
                tag.putBoolean("affectsShips", affectsShips);
                tag.putInt("targets", targets);
                tag.putBoolean("replacesGravity", replacesGravity);
                tag.putBoolean("applyToConnected", applyToConnected);
            }
            case CORE -> {
                tag.putInt("range", rangeValue);
                tag.putBoolean("attracting", attracting);
                tag.putBoolean("gradualFalloff", gradualFalloff);
                tag.putDouble("gravityAccel", accel);
                tag.putBoolean("surfaceSnap", surfaceSnap);
                tag.putBoolean("showParticles", showParticles);
                tag.putBoolean("affectsShips", affectsShips);
                tag.putInt("targets", targets);
                tag.putBoolean("replacesGravity", replacesGravity);
            }
            case NORMALIZER -> {
                tag.putString("localDown", localDown.getName());
                tag.putInt("range", rangeValue);
                tag.putDouble("gravityAccel", accel);
                tag.putBoolean("showParticles", showParticles);
                tag.putInt("targets", targets);
                tag.putBoolean("replacesGravity", replacesGravity);
            }
        }
        GravityNetwork.sendToServer(new UpdateGravityBlockSettingsPacket(pos, type, tag));
    }

    /** Invalid or empty input keeps the block's previous acceleration. */
    private double parseAccel() {
        try {
            double value = Double.parseDouble(accelText.trim());
            if (!Double.isFinite(value)) {
                return initialAccel;
            }
            return Mth.clamp(value, 0.0, 1.0);
        }
        catch (NumberFormatException e) {
            return initialAccel;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (accelBox != null) {
            accelBox.tick();
        }
        if (connectedFeedbackTicks > 0 && --connectedFeedbackTicks == 0 && connectedButton != null) {
            connectedButton.setMessage(connectedLabel());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);

        for (SectionHeader header : sectionHeaders) {
            int top = contentTop + header.y() - scroll;
            if (top < viewTop || top + SECTION_GAP > viewBottom) {
                continue;
            }
            int labelWidth = this.font.width(header.label());
            int textY = top + (SECTION_GAP - 8) / 2 - 1;
            graphics.drawString(this.font, header.label(), header.x(), textY, 0xA0A0A0);
            // thin separator from the label's end to the column's right edge
            int lineY = textY + 4;
            graphics.fill(header.x() + labelWidth + 6, lineY, header.x() + header.width(), lineY + 1, 0x50FFFFFF);
        }
        if (actionSeparatorY >= 0) {
            graphics.fill(actionLeft, actionSeparatorY, actionRight, actionSeparatorY + 1, 0x50FFFFFF);
        }

        if (accelBox != null && accelBox.visible) {
            graphics.drawString(this.font,
                Component.translatable("gravity_changer.gui.gravity_accel"),
                accelLabelX, accelBox.getY() + (WIDGET_HEIGHT - 8) / 2, 0xA0A0A0);
        }

        // where the content scrolls: a thin bar beside it, the thumb showing the part in view
        if (maxScroll > 0) {
            int track = viewBottom - viewTop;
            int thumb = Math.max(12, track * track / (track + maxScroll));
            int thumbTop = viewTop + (track - thumb) * scroll / maxScroll;
            graphics.fill(scrollBarX, viewTop, scrollBarX + 2, viewBottom, 0x30FFFFFF);
            graphics.fill(scrollBarX, thumbTop, scrollBarX + 2, thumbTop + thumb, 0xA0FFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Integer slider writing into {@link #rangeValue}. */
    private class IntSlider extends AbstractSliderButton {
        private final String labelKey;
        private final int min;
        private final int max;

        IntSlider(int x, int y, int width, String labelKey, int min, int max, int initial) {
            super(x, y, width, WIDGET_HEIGHT, Component.empty(),
                max <= min ? 0.0 : (initial - min) / (double) (max - min));
            this.labelKey = labelKey;
            this.min = min;
            this.max = max;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable(labelKey, rangeValue));
        }

        @Override
        protected void applyValue() {
            rangeValue = Mth.clamp(min + (int) Math.round(value * (max - min)), min, max);
        }
    }
}
