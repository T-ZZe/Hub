package fr.hubcore.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

/** Generateur de monde totalement vide : aucun bloc, aucune structure, aucun mob. */
public final class VoidChunkGenerator extends ChunkGenerator {

    private final int spawnY;

    public VoidChunkGenerator(int spawnY) {
        this.spawnY = spawnY;
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 0.5, spawnY, 0.5);
    }
}
