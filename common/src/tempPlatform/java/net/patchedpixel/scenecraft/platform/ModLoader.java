package net.patchedpixel.scenecraft.platform;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public final class ModLoader {
    private ModLoader() {}

    public static boolean isClient() {
        throw new UnsupportedOperationException();
    }

    public static boolean isModLoaded(String modId) {
        throw new UnsupportedOperationException();
    }

    public static Optional<String> getModVersion(String modId) {
        throw new UnsupportedOperationException();
    }

    public static List<LoadedMod> getLoadedMods() {
        throw new UnsupportedOperationException();
    }

    public static boolean isLoaderModId(String modId) {
        throw new UnsupportedOperationException();
    }

    public static Path getConfigDir() {
        throw new UnsupportedOperationException();
    }

    public static Path getOwnModRoot() {
        throw new UnsupportedOperationException();
    }
}
