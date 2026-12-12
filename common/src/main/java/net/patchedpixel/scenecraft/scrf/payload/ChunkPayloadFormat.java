package net.patchedpixel.scenecraft.scrf.payload;

public record ChunkPayloadFormat(
        int chunkX,
        int chunkZ,
        byte[] payload
) {
}
