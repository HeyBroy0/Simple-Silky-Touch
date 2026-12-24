package com.heybroy.simplesilkytouch;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Map;

public final class FeatureConfigScreen extends Screen {
    private final Screen parent;
    private final Map<ModFeature, Button> featureButtons = new EnumMap<>(ModFeature.class);

    public FeatureConfigScreen(Screen parent) {
        super(Component.literal("Simple Silky Touch"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        featureButtons.clear();

        ModFeature[] features = ModFeature.values();
        int columnWidth = 154;
        int gap = 8;
        int totalWidth = columnWidth * 2 + gap;
        int left = (width - totalWidth) / 2;
        int rows = (features.length + 1) / 2;
        int contentHeight = rows * 25;
        int top = Math.max(54, (height - contentHeight - 44) / 2);

        for (int index = 0; index < features.length; index++) {
            ModFeature feature = features[index];
            int column = index % 2;
            int row = index / 2;
            int x = left + column * (columnWidth + gap);
            int y = top + row * 25;

            Button button = Button.builder(label(feature), pressed -> toggle(feature))
                .bounds(x, y, columnWidth, 20)
                .build();
            featureButtons.put(feature, addRenderableWidget(button));
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
            .bounds(width / 2 - 75, height - 30, 150, 20)
            .build());
    }

    private void toggle(ModFeature feature) {
        FeatureConfig.setEnabled(feature, !FeatureConfig.isEnabled(feature));
        Button button = featureButtons.get(feature);
        if (button != null) {
            button.setMessage(label(feature));
        }
    }

    private Component label(ModFeature feature) {
        String state = FeatureConfig.isEnabled(feature) ? "ON" : "OFF";
        return Component.literal(feature.displayName() + ": " + state);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 20, -1);
        graphics.centeredText(
            font,
            Component.literal("Changes are saved immediately."),
            width / 2,
            38,
            0xFFA0A0A0
        );
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }
}
