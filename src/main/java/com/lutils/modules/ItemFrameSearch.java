package com.lutils.modules;

import com.lutils.LUtils;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemFrameSearch extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<List<Item>> itemList = sgGeneral.add(new ItemListSetting.Builder()
        .name("item-list")
        .description("Item frames holding any of these items are highlighted.")
        .build()
    );

    // Render

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the shapes are rendered.")
        .defaultValue(ShapeMode.Both)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("The side color of the highlighted item frames.")
        .defaultValue(new SettingColor(0, 255, 200, 80))
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color of the highlighted item frames.")
        .defaultValue(new SettingColor(0, 255, 200, 255))
        .build()
    );

    private final Setting<Boolean> tracer = sgRender.add(new BoolSetting.Builder()
        .name("tracer")
        .description("Draws a line from the camera to the highlighted item frames.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> tracerColor = sgRender.add(new ColorSetting.Builder()
        .name("tracer-color")
        .description("The color of the tracers.")
        .defaultValue(new SettingColor(0, 255, 200, 255))
        .visible(tracer::get)
        .build()
    );

    public ItemFrameSearch() {
        super(LUtils.CATEGORY, "item-frame-search", "Highlights item frames containing configured items.");
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;

        List<Item> items = itemList.get();
        if (items.isEmpty()) return;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof ItemFrameEntity itemFrame)) continue;

            ItemStack stack = itemFrame.getHeldItemStack();
            if (stack.isEmpty() || !items.contains(stack.getItem())) continue;

            event.renderer.box(itemFrame.getBoundingBox(), sideColor.get(), lineColor.get(), shapeMode.get(), 0);

            if (tracer.get()) {
                event.renderer.line(
                    RenderUtils.center.x, RenderUtils.center.y, RenderUtils.center.z,
                    itemFrame.getBoundingBox().getCenter().x,
                    itemFrame.getBoundingBox().getCenter().y,
                    itemFrame.getBoundingBox().getCenter().z,
                    tracerColor.get()
                );
            }
        }
    }
}
