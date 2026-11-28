package com.threecolumnsstudio.floatingdamageindicators.client.screen;

import java.nio.file.Path;
import java.util.function.Consumer;

import com.threecolumnsstudio.floatingdamageindicators.CustomDamageTypeStyles;
import com.threecolumnsstudio.floatingdamageindicators.DamageType;
import com.threecolumnsstudio.floatingdamageindicators.FloatingDamageIndicators;
import com.threecolumnsstudio.floatingdamageindicators.ModConfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

public final class FloatingDamageIndicatorsConfigScreen extends Screen {

    private static final int WIDGET_HEIGHT = 20;
    private static final int ROW_SPACING = 6;
    private static final int COLUMN_SPACING = 4;
    private static final int INITIAL_SCROLL_HEIGHT = 140;
    private static final int BUTTON_WIDTH = 100;
    private static final int CONTENT_H_MARGIN = 24;
    private static final int GENERAL_WIDTH = 240;
    private static final int FORMATS_WIDTH = 240;

    private final Screen parent;
    private final int initialTab;
    private final HeaderAndFooterLayout layout;
    private final TabManager tabManager;

    private TabNavigationBar tabNavigationBar;

    private boolean showDamage;
    private boolean showReceivedDamage;
    private boolean showHealing;

    public FloatingDamageIndicatorsConfigScreen(Screen parent) {
        this(parent, 0);
    }

    FloatingDamageIndicatorsConfigScreen(Screen parent, int initialTab) {
        super(Component.translatable("floatingdamageindicators.config.title"));
        this.parent = parent;
        this.initialTab = initialTab;
        this.layout = new HeaderAndFooterLayout(this);
        this.tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
        readConfig();
    }

    FloatingDamageIndicatorsConfigScreen withTab(int tab) {
        return new FloatingDamageIndicatorsConfigScreen(this.parent, tab);
    }

    private void readConfig() {
        ModConfig config = ModConfig.get();
        this.showDamage = config.showDamage;
        this.showReceivedDamage = config.showReceivedDamage;
        this.showHealing = config.showHealing;
    }

    @Override
    protected void init() {
        ScrollableLayout generalTab = new ScrollableLayout(this.minecraft, buildGeneralContent(), INITIAL_SCROLL_HEIGHT);
        ScrollableLayout formatsTab = new ScrollableLayout(this.minecraft, buildFormatsContent(), INITIAL_SCROLL_HEIGHT);
        ScrollableLayout customTab = new ScrollableLayout(this.minecraft, buildCustomContent(), INITIAL_SCROLL_HEIGHT);

        this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
            .addTabs(
                new ScrollConfigTab(Component.translatable("floatingdamageindicators.config.tab.general"), generalTab),
                new ScrollConfigTab(Component.translatable("floatingdamageindicators.config.tab.formats"), formatsTab),
                new ScrollConfigTab(Component.translatable("floatingdamageindicators.config.tab.custom"), customTab)
            )
            .build();
        this.addRenderableWidget(this.tabNavigationBar);

        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("floatingdamageindicators.config.apply"), button -> apply())
            .width(BUTTON_WIDTH)
            .build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
            .width(BUTTON_WIDTH)
            .build());

        this.layout.visitWidgets(this::addRenderableWidget);
        this.tabNavigationBar.selectTab(Math.max(0, Math.min(this.initialTab, 2)), false);
        this.repositionElements();
    }

    private GridLayout buildGeneralContent() {
        int widgetWidth = Math.min(GENERAL_WIDTH,
            Math.max(160, this.width - CONTENT_H_MARGIN * 2));
        GridLayout grid = new GridLayout();
        grid.columnSpacing(COLUMN_SPACING).rowSpacing(ROW_SPACING);

        GridLayout.RowHelper rows = grid.createRowHelper(1);
        Tooltip serverSide = Tooltip.create(Component.translatable("floatingdamageindicators.config.server_side"));
        rows.addChild(toggle("floatingdamageindicators.config.show_damage", this.showDamage,
            value -> this.showDamage = value, widgetWidth, serverSide));
        rows.addChild(toggle("floatingdamageindicators.config.show_received_damage", this.showReceivedDamage,
            value -> this.showReceivedDamage = value, widgetWidth, serverSide));
        rows.addChild(toggle("floatingdamageindicators.config.show_healing", this.showHealing,
            value -> this.showHealing = value, widgetWidth, serverSide));
        rows.addChild(Button.builder(Component.translatable("floatingdamageindicators.config.open_config"),
                button -> openConfigFile())
            .width(widgetWidth)
            .tooltip(Tooltip.create(Component.translatable("floatingdamageindicators.config.open_config.tooltip")))
            .build());

        return grid;
    }

    private GridLayout buildFormatsContent() {
        GridLayout grid = new GridLayout();
        grid.columnSpacing(COLUMN_SPACING).rowSpacing(ROW_SPACING);

        GridLayout.RowHelper rows = grid.createRowHelper(1);
        for (DamageType type : DamageType.values()) {
            rows.addChild(Button.builder(FormatLabels.forType(type),
                    button -> this.minecraft.setScreen(new FormatConfigScreen(this, type)))
                .width(FORMATS_WIDTH)
                .build());
        }
        rows.addChild(Button.builder(Component.translatable("floatingdamageindicators.config.reset_formats"),
                button -> openResetFormatsConfirmation())
            .width(FORMATS_WIDTH)
            .build());

        return grid;
    }

    private GridLayout buildCustomContent() {
        GridLayout grid = new GridLayout();
        grid.columnSpacing(COLUMN_SPACING).rowSpacing(ROW_SPACING);

        GridLayout.RowHelper rows = grid.createRowHelper(1);
        rows.addChild(Button.builder(Component.translatable("floatingdamageindicators.config.open_custom"),
                button -> openCustomFile())
            .width(GENERAL_WIDTH)
            .tooltip(Tooltip.create(Component.translatable("floatingdamageindicators.config.open_custom.tooltip")))
            .build());

        return grid;
    }

    private CycleButton<Boolean> toggle(String translationKey, boolean initialValue, Consumer<Boolean> setter,
                                        int width, Tooltip tooltip) {
        CycleButton<Boolean> button = CycleButton.onOffBuilder(initialValue)
            .create(0, 0, width, WIDGET_HEIGHT, Component.translatable(translationKey),
                (cycleButton, value) -> setter.accept(value));
        button.setTooltip(tooltip);
        return button;
    }

    private void openResetFormatsConfirmation() {
        this.minecraft.setScreen(new ConfirmScreen(
            confirmed -> {
                if (confirmed) {
                    ModConfig.resetFormats();
                    Path configDir = FloatingDamageIndicators.CONFIG_DIR;
                    if (configDir != null) {
                        ModConfig.updateToggles(configDir);
                        ModConfig.updateFormats(configDir);
                    }
                    this.minecraft.setScreen(this.withTab(1));
                } else {
                    this.minecraft.setScreen(this);
                }
            },
            Component.translatable("floatingdamageindicators.config.reset_formats.title"),
            Component.translatable("floatingdamageindicators.config.reset_formats.message"),
            Component.translatable("floatingdamageindicators.config.reset_formats.confirm"),
            CommonComponents.GUI_CANCEL));
    }

    private void openConfigFile() {
        Path configDir = FloatingDamageIndicators.CONFIG_DIR;
        if (configDir != null) {
            Util.getPlatform().openPath(configDir.resolve(ModConfig.FILE_NAME));
        }
    }

    private void openCustomFile() {
        Path configDir = FloatingDamageIndicators.CONFIG_DIR;
        if (configDir != null) {
            CustomDamageTypeStyles.ensureExists(configDir);
            Util.getPlatform().openPath(configDir.resolve(CustomDamageTypeStyles.FILE_NAME));
        }
    }

    private void apply() {
        ModConfig config = ModConfig.get();
        config.showDamage = this.showDamage;
        config.showReceivedDamage = this.showReceivedDamage;
        config.showHealing = this.showHealing;
        Path configDir = FloatingDamageIndicators.CONFIG_DIR;
        if (configDir != null) {
            ModConfig.updateToggles(configDir);
        }
        onClose();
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
        this.minecraft.setScreen(this.parent);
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
