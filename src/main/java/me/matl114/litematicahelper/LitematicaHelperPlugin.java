package me.matl114.litematicahelper;

import me.matl114.hacks.SurvivalTasks;
import me.matl114.litematicahelper.modules.LitematicaHelper;
import me.matl114.hooks.LitematicaHooks;
import me.matl114.plugins.SlimefunHelperPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class LitematicaHelperPlugin implements SlimefunHelperPlugin {
    public static final String MOD_ID = "litematica_helper";

    @Override
    public void onConfigBootstrap() {}

    @Override
    public void onListenerBootstrap() {}

    @Override
    public void onModuleBootstrap() {
        if (!LitematicaHooks.getInstance().isEnabled()) {
            throw new IllegalStateException(
                    "Litematica is required, but SlimefunHelper could not initialize LitematicaHooks.");
        }
        SurvivalTasks.getModuleManager().registerFactories(manager -> new LitematicaHelper().register(manager));
    }

    @Override
    public void postInitialize() {
        if (Boolean.getBoolean("litematicahelper.preloadMixinTargets")) {
            preloadMixinTargets();
        }
    }

    /** Dev check (set by runClient): load every mixin target now so injection errors surface at startup. */
    private static void preloadMixinTargets() {
        String[] targets = {
            "fi.dy.masa.litematica.schematic.verifier.SchematicVerifier",
            "fi.dy.masa.litematica.render.schematic.ChunkRendererSchematicVbo",
            "fi.dy.masa.litematica.util.SchematicUtils"
        };
        ClassLoader loader = LitematicaHelperPlugin.class.getClassLoader();
        for (String target : targets) {
            try {
                Class.forName(target, false, loader);
                System.out.println("[LitematicaHelper] Mixin target loaded: " + target);
            } catch (Throwable throwable) {
                throw new IllegalStateException("Failed to load mixin target " + target, throwable);
            }
        }
    }

    @Override
    public String getPluginId() {
        return MOD_ID;
    }

    @Override
    public ModContainer getContainer() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .orElseThrow(() -> new IllegalStateException("Litematica Helper plugin container not found."));
    }
}
