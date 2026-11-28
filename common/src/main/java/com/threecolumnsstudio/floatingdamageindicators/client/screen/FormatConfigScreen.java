package com.threecolumnsstudio.floatingdamageindicators.client.screen;

import com.threecolumnsstudio.floatingdamageindicators.DamageType;
import com.threecolumnsstudio.floatingdamageindicators.FloatingDamageIndicators;
import com.threecolumnsstudio.floatingdamageindicators.HealTargets;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class FormatConfigScreen extends Screen {

    private static final int WIDGET_WIDTH = 300;
    private static final int WIDGET_HEIGHT = 20;
    private static final int ROW_SPACING = 6;
    private static final int INITIAL_SCROLL_HEIGHT = 120;
    private static final int BUTTON_WIDTH = 100;
    private static final int FIELD_SPACING = 4;
    private static final int PREFIX_FIELD_WIDTH = 180;
    private static final int MIN_HEAL_FIELD_WIDTH = 80;

    private final FloatingDamageIndicatorsConfigScreen parent;
    private final DamageType type;
    private final HeaderAndFooterLayout layout;
    private final TabManager tabManager;

    private TabNavigationBar tabNavigationBar;

    private boolean enabled;
    private boolean showDamage;
    private String prefix;
    private String color;
    private float minHealAmount;
    private HealTargets healTargets;

    public FormatConfigScreen(FloatingDamageIndicatorsConfigScreen parent, DamageType type) {
        super(FormatLabels.forType(type));
        this.parent = parent;
        this.type = type;
        this.layout = new HeaderAndFooterLayout(this);
        this.tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
        readConfig();
    }

    private void readConfig() {
        ModConfig config = ModConfig.get();
        ModConfig.FormatEntry format = config.getEffectiveFormat(this.type);
        this.enabled = format.enabled;
        this.showDamage = format.showDamage;
        this.prefix = ModConfig.sanitizePrefix(this.type, format.prefix);
        this.color = ModConfig.sanitizeColor(this.type, format.color);
        if (this.type == DamageType.HEAL) {
            this.minHealAmount = config.minHealAmount;
            this.healTargets = config.healTargets == null ? ModConfig.DEFAULT_HEAL_TARGETS : config.healTargets;
        }
    }

    @Override
    protected void init() {
        ScrollableLayout content = new ScrollableLayout(this.minecraft, buildContentGrid(), INITIAL_SCROLL_HEIGHT);

        this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
            .addTabs(new ScrollConfigTab(FormatLabels.forType(this.type), content))
            .build();
        this.addRenderableWidget(this.tabNavigationBar);

        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("floatingdamageindicators.config.apply"),
                button -> apply())
            .width(BUTTON_WIDTH)
            .build());
        footer.addChild(Button.builder(CommonComponents.GUI_BACK, button -> onClose())
            .width(BUTTON_WIDTH)
            .build());

        this.layout.visitWidgets(this::addRenderableWidget);
        this.tabNavigationBar.selectTab(0, false);
        this.repositionElements();
    }

    private GridLayout buildContentGrid() {
        GridLayout grid = new GridLayout();
        grid.columnSpacing(FIELD_SPACING).rowSpacing(ROW_SPACING);

        GridLayout.RowHelper rows = grid.createRowHelper(1);

        CycleButton<Boolean> enabledButton = CycleButton.onOffBuilder(this.enabled)
            .create(0, 0, WIDGET_WIDTH, WIDGET_HEIGHT, Component.translatable("floatingdamageindicators.config.enabled"),
                (button, value) -> this.enabled = value);
        if (this.type == DamageType.INSTANT_KILL) {
            enabledButton.setTooltip(Tooltip.create(
                Component.translatable("floatingdamageindicators.config.instant_kill_server_side")));
        }
        rows.addChild(enabledButton);

        rows.addChild(CycleButton.onOffBuilder(this.showDamage)
            .create(0, 0, WIDGET_WIDTH, WIDGET_HEIGHT,
                Component.translatable("floatingdamageindicators.config.show_number"),
                (button, value) -> this.showDamage = value));

        rows.addChild(prefixRow());
        rows.addChild(colorRow());
        if (this.type == DamageType.HEAL) {
            rows.addChild(healTargetsButton());
            rows.addChild(minHealRow());
        }

        return grid;
    }

    private LinearLayout prefixRow() {
        int labelWidth = WIDGET_WIDTH - PREFIX_FIELD_WIDTH - FIELD_SPACING;
        LinearLayout row = LinearLayout.horizontal().spacing(FIELD_SPACING);
        row.addChild(new StringWidget(labelWidth, WIDGET_HEIGHT,
            Component.translatable("floatingdamageindicators.config.prefix"), this.font));

        EditBox field = new EditBox(this.font, PREFIX_FIELD_WIDTH, WIDGET_HEIGHT,
            Component.translatable("floatingdamageindicators.config.prefix"));
        field.setMaxLength(ModConfig.MAX_PREFIX_CODE_POINTS);
        field.setValue(this.prefix);
        field.setResponder(value -> this.prefix = value);
        field.setTooltip(Tooltip.create(
            Component.translatable("floatingdamageindicators.config.prefix_hint")));
        row.addChild(field);
        return row;
    }

    private LinearLayout colorRow() {
        int labelWidth = WIDGET_WIDTH - ColorField.WIDTH - FIELD_SPACING;
        LinearLayout row = LinearLayout.horizontal().spacing(FIELD_SPACING);
        row.addChild(new StringWidget(labelWidth, WIDGET_HEIGHT,
            Component.translatable("floatingdamageindicators.config.color"), this.font));

        ColorField field = new ColorField(this.font,
            Component.translatable("floatingdamageindicators.config.color"), this.color);
        field.setResponder(value -> this.color = value);
        field.setTooltip(Tooltip.create(
            Component.translatable("floatingdamageindicators.config.color_hint")));
        row.addChild(field);
        return row;
    }

    private CycleButton<HealTargets> healTargetsButton() {
        CycleButton<HealTargets> button = CycleButton.builder(
                value -> Component.translatable(value.translationKey()),
                this.healTargets == null ? ModConfig.DEFAULT_HEAL_TARGETS : this.healTargets)
            .withValues(HealTargets.values())
            .create(0, 0, WIDGET_WIDTH, WIDGET_HEIGHT,
                Component.translatable("floatingdamageindicators.config.heal_targets"),
                (cycleButton, value) -> this.healTargets = value);
        button.setTooltip(Tooltip.create(
            Component.translatable("floatingdamageindicators.config.server_side")));
        return button;
    }

    private LinearLayout minHealRow() {
        int labelWidth = WIDGET_WIDTH - MIN_HEAL_FIELD_WIDTH - FIELD_SPACING;
        LinearLayout row = LinearLayout.horizontal().spacing(FIELD_SPACING);
        row.addChild(new StringWidget(labelWidth, WIDGET_HEIGHT,
            Component.translatable("floatingdamageindicators.config.min_heal"), this.font));

        EditBox field = new EditBox(this.font, MIN_HEAL_FIELD_WIDTH, WIDGET_HEIGHT,
            Component.translatable("floatingdamageindicators.config.min_heal"));
        field.setValue(Float.toString(this.minHealAmount));
        field.setResponder(value -> {
            Float parsed = parseMinHeal(value);
            if (parsed != null) {
                this.minHealAmount = parsed;
            }
        });
        field.setTooltip(Tooltip.create(
            Component.translatable("floatingdamageindicators.config.min_heal_hint")));
        row.addChild(field);
        return row;
    }

    private static Float parseMinHeal(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            float value = Float.parseFloat(text.trim());
            return Float.isFinite(value) && value >= 0.0f ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void apply() {
        ModConfig config = ModConfig.get();
        ModConfig.FormatEntry format = config.ensureFormat(this.type);
        format.enabled = this.enabled;
        format.showDamage = this.showDamage;
        format.prefix = ModConfig.sanitizePrefix(this.type, this.prefix);
        format.color = ModConfig.sanitizeColor(this.type, this.color);
        if (this.type == DamageType.HEAL) {
            config.minHealAmount = ModConfig.sanitizeMinHeal(this.minHealAmount);
            config.healTargets = this.healTargets == null ? ModConfig.DEFAULT_HEAL_TARGETS : this.healTargets;
            if (FloatingDamageIndicators.CONFIG_DIR != null) {
                ModConfig.updateToggles(FloatingDamageIndicators.CONFIG_DIR);
            }
        }
        if (FloatingDamageIndicators.CONFIG_DIR != null) {
            ModConfig.updateFormats(FloatingDamageIndicators.CONFIG_DIR);
        }
        this.minecraft.setScreen(this.parent.withTab(1));
    }

    @Override
    protected void repositionElements() {
        if (this.tabNavigationBar == null) {
            return;
        }
        this.tabNavigationBar.updateWidth(this.width);
        int headerBottom = this.tabNavigationBar.getRectangle().bottom();
        ScreenRectangle tabArea = new ScreenRectangle(0, headerBottom, this.width,
            this.height - this.layout.getFooterHeight() - headerBottom);
        this.tabManager.setTabArea(tabArea);
        this.layout.setHeaderHeight(headerBottom);
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent.withTab(1));
    }

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, CreateWorldScreen.TAB_HEADER_BACKGROUND,
            0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16);
        this.extractMenuBackground(graphics, 0, this.layout.getHeaderHeight(), this.width, this.height);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR,
            0, this.height - this.layout.getFooterHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
    }
}
