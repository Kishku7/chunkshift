package com.kishku7.spawnshift.client;

import com.kishku7.spawnshift.ShiftStore;
import com.kishku7.spawnshift.SpawnShift;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** The three coordinate boxes and the Nether checkbox. Blank boxes mean a normal world. */
public class SpawnShiftScreen extends Screen {
    private static final int WIDTH = 260;

    private final @Nullable Screen parent;
    private @Nullable String x;
    private @Nullable String y;
    private @Nullable String z;
    private boolean nether;
    private String error = "";

    public SpawnShiftScreen(final @Nullable Screen parent) {
        super(Component.literal("Spawn Shift"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        SpawnShift current = ShiftStore.draft();
        if (this.x == null) {
            this.x = current == null ? "" : Integer.toString(current.x());
            this.y = current == null || current.y() == null ? "" : current.y().toString();
            this.z = current == null ? "" : Integer.toString(current.z());
            this.nether = current == null || current.nether();
        }

        LinearLayout layout = LinearLayout.vertical().spacing(4);
        layout.addChild(new StringWidget(WIDTH, 12, this.title, this.font));
        layout.addChild(new StringWidget(WIDTH, 12, Component.literal("Spot in the seed to move to spawn"), this.font));
        this.field(layout, "X", this.x, value -> this.x = value);
        this.field(layout, "Y (optional)", this.y == null ? "" : this.y, value -> this.y = value);
        this.field(layout, "Z", this.z == null ? "" : this.z, value -> this.z = value);
        layout.addChild(Checkbox.builder(Component.literal("Shift the Nether also?"), this.font)
                .selected(this.nether)
                .onValueChange((box, value) -> this.nether = value)
                .build());
        StringWidget message = layout.addChild(new StringWidget(WIDTH, 12, Component.literal(this.error), this.font));
        LinearLayout buttons = layout.addChild(LinearLayout.horizontal().spacing(4));
        buttons.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.accept(message)).width(128).build());
        buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, b -> this.onClose()).width(128).build());
        layout.arrangeElements();
        FrameLayout.centerInRectangle(layout, this.getRectangle());
        layout.visitWidgets(this::addRenderableWidget);
    }

    private void field(final LinearLayout layout, final String name, final String value, final java.util.function.Consumer<String> store) {
        layout.addChild(new StringWidget(WIDTH, 10, Component.literal(name), this.font));
        EditBox box = new EditBox(this.font, WIDTH, 18, Component.literal(name));
        box.setMaxLength(12);
        box.setValue(value);
        box.setResponder(store);
        layout.addChild(box);
    }

    private void accept(final StringWidget message) {
        String sx = this.x == null ? "" : this.x;
        String sy = this.y == null ? "" : this.y;
        String sz = this.z == null ? "" : this.z;
        if (sx.isBlank() && sy.isBlank() && sz.isBlank()) {
            ShiftStore.setDraft(null);
            this.onClose();
            return;
        }
        try {
            ShiftStore.setDraft(SpawnShift.parse(sx, sy, sz, this.nether));
            this.onClose();
        } catch (NumberFormatException e) {
            this.error = "X and Z need whole numbers";
            message.setMessage(Component.literal(this.error));
        } catch (IllegalArgumentException e) {
            this.error = e.getMessage();
            message.setMessage(Component.literal(this.error));
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
