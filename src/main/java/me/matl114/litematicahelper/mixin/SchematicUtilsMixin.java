package me.matl114.litematicahelper.mixin;

import fi.dy.masa.malilib.util.LayerRange;
import me.matl114.litematicahelper.validation.SchematicValidation;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Lets Litematica replace blocks outside the render layer range when bypassed. */
@Mixin(targets = "fi.dy.masa.litematica.util.SchematicUtils", remap = false)
public abstract class SchematicUtilsMixin {
    @Redirect(
            method = "replaceAllIdenticalBlocks",
            at = @At(
                    value = "INVOKE",
                    // No descriptor: matches both intermediary (production) and named (dev) Direction.Axis.
                    target = "Lfi/dy/masa/malilib/util/LayerRange;getClampedValue",
                    remap = false),
            remap = false)
    private static int litematicahelper$bypassLayerRange(LayerRange range, int value, Direction.Axis axis) {
        return SchematicValidation.isLayerRangeBypassed() ? value : range.getClampedValue(value, axis);
    }
}
