/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.shedaniel.clothconfig2.api.AbstractConfigListEntry
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.Tooltip
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.narration.NarratableEntry
 *  net.minecraft.network.chat.Component
 */
package varmite.verity.gui;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

public class ConfigButtonEntry
extends AbstractConfigListEntry<Void> {
    private final Button button;

    public ConfigButtonEntry(Component fieldName, Component buttonText, Component tooltipText, Runnable onClick) {
        super(fieldName, false);
        this.button = Button.m_253074_((Component)buttonText, b -> onClick.run()).m_252987_(0, 0, 150, 20).m_257505_(Tooltip.m_257550_((Component)tooltipText)).m_253136_();
    }

    public Void getValue() {
        return null;
    }

    public Optional<Void> getDefaultValue() {
        return Optional.empty();
    }

    public void save() {
    }

    public void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta) {
        super.render(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        int n = y + entryHeight / 2;
        Objects.requireNonNull(Minecraft.m_91087_().f_91062_);
        int textY = n - 9 / 2;
        graphics.m_280614_(Minecraft.m_91087_().f_91062_, this.getFieldName(), x, textY, 0xFFFFFF, false);
        this.button.m_252865_(x + entryWidth - 150);
        this.button.m_253211_(y + entryHeight / 2 - 10);
        this.button.m_88315_(graphics, mouseX, mouseY, delta);
    }

    public List<? extends GuiEventListener> m_6702_() {
        return Collections.singletonList(this.button);
    }

    public List<? extends NarratableEntry> narratables() {
        return Collections.singletonList(this.button);
    }
}

