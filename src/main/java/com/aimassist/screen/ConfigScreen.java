package com.aimassist.screen;

import com.aimassist.config.AimAssistConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * In-game configuration screen for the Aim Assist mod.
 * Open with the configured keybind (default: G).
 */
public class ConfigScreen extends Screen {

    private final Screen parent;

    // Widget references so we can read values on close
    private EnableToggleButton enableButton;
    private LabeledSlider strengthSlider;
    private LabeledSlider rangeSlider;
    private LabeledSlider fovSlider;

    public ConfigScreen(Screen parent) {
        super(Text.literal("§b⊕ §lAim Assist Config"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int startY = this.height / 2 - 90;
        int sliderW = 220;
        int rowH = 30;

        // ── Enable / Disable toggle ───────────────────────────────────────
        enableButton = new EnableToggleButton(cx - 110, startY, 220, 20, AimAssistConfig.INSTANCE.enabled);
        this.addDrawableChild(enableButton);

        // ── Strength slider ───────────────────────────────────────────────
        strengthSlider = new LabeledSlider(cx - sliderW / 2, startY + rowH, sliderW, 20,
                "Assist Strength", "%", AimAssistConfig.INSTANCE.assistStrength, 0, 100);
        this.addDrawableChild(strengthSlider);

        // ── Detection range slider ────────────────────────────────────────
        rangeSlider = new LabeledSlider(cx - sliderW / 2, startY + rowH * 2, sliderW, 20,
                "Detection Range", " blocks", AimAssistConfig.INSTANCE.detectionRange, 4, 64);
        this.addDrawableChild(rangeSlider);

        // ── FOV cone slider ───────────────────────────────────────────────
        fovSlider = new LabeledSlider(cx - sliderW / 2, startY + rowH * 3, sliderW, 20,
                "Tracking FOV", "°", AimAssistConfig.INSTANCE.fovDegrees, 5, 90);
        this.addDrawableChild(fovSlider);

        // ── Done button ───────────────────────────────────────────────────
        ButtonWidget doneBtn = ButtonWidget.builder(Text.literal("§aDone"), btn -> this.close())
                .dimensions(cx - 75, startY + rowH * 5, 150, 20)
                .tooltip(Tooltip.of(Text.literal("Save and close")))
                .build();
        this.addDrawableChild(doneBtn);

        // ── Reset to defaults ─────────────────────────────────────────────
        ButtonWidget resetBtn = ButtonWidget.builder(Text.literal("§cReset Defaults"), btn -> resetDefaults())
                .dimensions(cx - 75, startY + rowH * 5 + 24, 150, 20)
                .tooltip(Tooltip.of(Text.literal("Restore all settings to default values")))
                .build();
        this.addDrawableChild(resetBtn);
    }

    private void resetDefaults() {
        AimAssistConfig defaults = new AimAssistConfig();
        enableButton.setEnabled(defaults.enabled);
        strengthSlider.setValue(defaults.assistStrength);
        rangeSlider.setValue(defaults.detectionRange);
        fovSlider.setValue(defaults.fovDegrees);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Translucent background panel
        int panelX = this.width / 2 - 130;
        int panelY = this.height / 2 - 100;
        context.fill(panelX, panelY, panelX + 260, panelY + 215, 0xCC000000);
        context.drawBorder(panelX, panelY, 260, 215, 0xFF4DAAFF);

        // Title
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                panelY + 8,
                0xFFFFFF
        );

        // Section labels beside sliders (drawn above each slider)
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        // Persist values back to config
        AimAssistConfig cfg = AimAssistConfig.INSTANCE;
        cfg.enabled = enableButton.isEnabled();
        cfg.assistStrength = (float) strengthSlider.getValue();
        cfg.detectionRange = (float) rangeSlider.getValue();
        cfg.fovDegrees = (float) fovSlider.getValue();
        AimAssistConfig.save();

        if (this.client != null) this.client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false; // Keep game running while config is open
    }

    // ──────────────────────────────────────────────────────────────────────
    // Inner widget: labelled slider
    // ──────────────────────────────────────────────────────────────────────

    public static class LabeledSlider extends SliderWidget {

        private final String label;
        private final String unit;
        private final double min;
        private final double max;
        private double currentValue;

        public LabeledSlider(int x, int y, int width, int height,
                             String label, String unit,
                             double initialValue, double min, double max) {
            super(x, y, width, height, Text.empty(), (initialValue - min) / (max - min));
            this.label = label;
            this.unit = unit;
            this.min = min;
            this.max = max;
            this.currentValue = initialValue;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            currentValue = min + (max - min) * this.value;
            String display;
            if (unit.equals(" blocks") || unit.equals("°")) {
                display = String.format("%.0f", currentValue);
            } else {
                display = String.format("%.0f", currentValue);
            }
            setMessage(Text.literal("§7" + label + ": §f" + display + unit));
        }

        @Override
        protected void applyValue() {
            currentValue = min + (max - min) * this.value;
        }

        public double getValue() {
            return currentValue;
        }

        public void setValue(double newValue) {
            this.value = (newValue - min) / (max - min);
            this.currentValue = newValue;
            updateMessage();
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // Inner widget: enable/disable toggle button
    // ──────────────────────────────────────────────────────────────────────

    public static class EnableToggleButton extends ButtonWidget {

        private boolean enabled;

        public EnableToggleButton(int x, int y, int width, int height, boolean initialState) {
            super(x, y, width, height, buildLabel(initialState), btn -> {
                EnableToggleButton self = (EnableToggleButton) btn;
                self.setEnabled(!self.enabled);
            }, DEFAULT_NARRATION_SUPPLIER);
            this.enabled = initialState;
        }

        private static Text buildLabel(boolean enabled) {
            return Text.literal(enabled ? "§aAim Assist: §lON" : "§cAim Assist: §lOFF");
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
            setMessage(buildLabel(enabled));
        }

        public boolean isEnabled() {
            return enabled;
        }
    }
}
