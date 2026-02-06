package tech.thatgravyboat.hyconfig.utils;

import com.hypixel.hytale.protocol.packets.interface_.CustomUICommand;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;

import javax.annotation.Nonnull;
import java.util.List;

public class ChildUICommandBuilder extends UICommandBuilder {

    private final UICommandBuilder parent;
    private final String selector;

    public ChildUICommandBuilder(UICommandBuilder parent, String selector) {
        super();
        this.parent = parent;
        this.selector = selector;
    }

    private String wrap(String selector) {
        return (this.selector + " " + selector).trim();
    }

    @Nonnull
    @Override
    public UICommandBuilder clear(String selector) {
        return this.parent.clear(wrap(selector));
    }

    @Nonnull
    @Override
    public UICommandBuilder remove(String selector) {
        return this.parent.remove(wrap(selector));
    }

    @Nonnull
    @Override
    public UICommandBuilder append(String documentPath) {
        return this.parent.append(wrap(""), documentPath);
    }

    @Nonnull
    @Override
    public UICommandBuilder append(String selector, String documentPath) {
        return this.parent.append(wrap(selector), documentPath);
    }

    @Nonnull
    @Override
    public UICommandBuilder appendInline(String selector, String document) {
        return this.parent.appendInline(wrap(selector), document);
    }

    @Nonnull
    @Override
    public UICommandBuilder insertBefore(String selector, String documentPath) {
        return this.parent.insertBefore(wrap(selector), documentPath);
    }

    @Nonnull
    @Override
    public UICommandBuilder insertBeforeInline(String selector, String document) {
        return this.parent.insertBeforeInline(wrap(selector), document);
    }

    @Nonnull
    @Override
    public <T> UICommandBuilder set(String selector, @Nonnull Value<T> ref) {
        return this.parent.set(wrap(selector), ref);
    }

    @Nonnull
    @Override
    public UICommandBuilder setNull(String selector) {
        return this.parent.setNull(wrap(selector));
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, @Nonnull String str) {
        return this.parent.set(wrap(selector), str);
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, @Nonnull Message message) {
        return this.parent.set(wrap(selector), message);
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, boolean b) {
        return this.parent.set(wrap(selector), b);
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, float n) {
        return this.parent.set(wrap(selector), n);
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, int n) {
        return this.parent.set(wrap(selector), n);
    }

    @Nonnull
    @Override
    public UICommandBuilder set(String selector, double n) {
        return this.parent.set(wrap(selector), n);
    }

    @Nonnull
    @Override
    public UICommandBuilder setObject(String selector, @Nonnull Object data) {
        return this.parent.setObject(wrap(selector), data);
    }

    @Nonnull
    @Override
    public <T> UICommandBuilder set(String selector, @Nonnull T[] data) {
        return this.parent.set(wrap(selector), data);
    }

    @Nonnull
    @Override
    public <T> UICommandBuilder set(String selector, @Nonnull List<T> data) {
        return this.parent.set(wrap(selector), data);
    }

    @Nonnull
    @Override
    public CustomUICommand[] getCommands() {
        return this.parent.getCommands();
    }
}
