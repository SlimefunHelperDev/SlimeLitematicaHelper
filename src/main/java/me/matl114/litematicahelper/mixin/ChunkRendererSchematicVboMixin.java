package me.matl114.litematicahelper.mixin;

import me.matl114.litematicahelper.validation.SchematicValidation;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Applies fuzzy block-state matching to Litematica's schematic overlay. */
@Mixin(targets = "fi.dy.masa.litematica.render.schematic.ChunkRendererSchematicVbo", remap = false)
public abstract class ChunkRendererSchematicVboMixin {
    @ModifyVariable(method = "getOverlayType", at = @At("HEAD"), argsOnly = true, ordinal = 1, remap = false)
    private BlockState litematicahelper$fuzzyMatchClient(BlockState value, BlockState stateSchematic, BlockState stateClient) {
        return SchematicValidation.substituteFound(stateSchematic, value);
    }
}
