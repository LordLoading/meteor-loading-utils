package com.lutils.modules;

import com.lutils.LUtils;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.text.Text;

import java.util.List;

public class SignSearch extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    // General

    private final Setting<List<String>> searchList = sgGeneral.add(new StringListSetting.Builder()
        .name("search-list")
        .description("Signs containing any of these texts are highlighted.")
        .build()
    );

    private final Setting<Boolean> caseInsensitive = sgGeneral.add(new BoolSetting.Builder()
        .name("ignore-case")
        .description("Ignores case when matching sign text.")
        .defaultValue(true)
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
        .description("The side color of the highlighted signs.")
        .defaultValue(new SettingColor(0, 255, 200, 80))
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("The line color of the highlighted signs.")
        .defaultValue(new SettingColor(0, 255, 200, 255))
        .build()
    );

    private final Setting<Boolean> tracer = sgRender.add(new BoolSetting.Builder()
        .name("tracer")
        .description("Draws a line from the camera to the highlighted signs.")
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

    public SignSearch() {
        super(LUtils.CATEGORY, "sign-search", "Highlights signs containing configured text.");
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.world == null || mc.player == null) return;

        for (BlockEntity blockEntity : Utils.blockEntities()) {
            if (!(blockEntity instanceof SignBlockEntity sign)) continue;

            String front = getText(sign.getFrontText());
            String back = getText(sign.getBackText());
            if (!matches(front, back)) continue;

            event.renderer.box(blockEntity.getPos(), sideColor.get(), lineColor.get(), shapeMode.get(), 0);

            if (tracer.get()) {
                event.renderer.line(
                    RenderUtils.center.x, RenderUtils.center.y, RenderUtils.center.z,
                    blockEntity.getPos().getX() + 0.5, blockEntity.getPos().getY() + 0.5, blockEntity.getPos().getZ() + 0.5,
                    tracerColor.get()
                );
            }
        }
    }

    private boolean matches(String front, String back) {
        List<String> search = searchList.get();
        if (search.isEmpty()) return false;

        for (String value : search) {
            if (value.isEmpty()) continue;

            if (caseInsensitive.get()) {
                String lowerValue = value.toLowerCase();
                if (front.toLowerCase().contains(lowerValue) || back.toLowerCase().contains(lowerValue)) return true;
            } else {
                if (front.contains(value) || back.contains(value)) return true;
            }
        }

        return false;
    }

    private String getText(SignText signText) {
        StringBuilder text = new StringBuilder();

        for (Text line : signText.getMessages(false)) {
            String lineText = line.getString().trim();
            if (lineText.isEmpty()) continue;
            if (!text.isEmpty()) text.append('\n');
            text.append(lineText);
        }

        return text.toString();
    }
}
