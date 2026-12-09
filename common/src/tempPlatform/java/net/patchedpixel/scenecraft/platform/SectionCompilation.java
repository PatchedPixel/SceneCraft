package net.patchedpixel.scenecraft.platform;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;

public final class SectionCompilation {
    private SectionCompilation() {}

    public static void compileAsync(SectionRenderDispatcher.RenderSection section, RenderRegionCache cache, ClientLevel level) {
        throw new UnsupportedOperationException();
    }
}
