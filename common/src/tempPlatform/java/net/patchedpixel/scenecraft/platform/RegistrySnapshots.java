package net.patchedpixel.scenecraft.platform;

import java.io.IOException;
import java.io.InputStream;

public final class RegistrySnapshots {
    // Compile-time constant: its value is inlined into callers, so it must stay identical in every loader.
    public static final String ENTRY = "registries.bin";

    private RegistrySnapshots() {}

    public static byte[] capture() {
        throw new UnsupportedOperationException();
    }

    public static boolean apply(InputStream in) throws IOException {
        throw new UnsupportedOperationException();
    }

    public static void revert() {
        throw new UnsupportedOperationException();
    }

    public static void reloadDefaultSyncedConfigs() {
        throw new UnsupportedOperationException();
    }

    public static void unloadSyncedConfigs() {
        throw new UnsupportedOperationException();
    }
}
