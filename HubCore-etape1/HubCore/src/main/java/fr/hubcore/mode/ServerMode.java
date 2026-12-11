package fr.hubcore.mode;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * Un mode de jeu accessible depuis le Hub (Hardcore, FFA, Event...).
 * Pour ajouter un mode : creer une classe qui etend BaseMode,
 * l'enregistrer dans ModeManager et ajouter sa section dans config.yml.
 */
public interface ServerMode {

    /** Identifiant unique (cle dans config.yml, argument de /hub npc). */
    String id();

    /** Nom affichable (MiniMessage). */
    String displayName();

    /** Monde dedie, ou null s'il n'est pas charge. */
    World world();

    Location spawn();

    /** Cree/charge le monde du mode. */
    void load();

    void teleport(Player player);

    /** Si true, un joueur qui se reconnecte dans ce monde n'est pas renvoye au Hub. */
    default boolean keepPositionOnRejoin() {
        return false;
    }
}
