package fr.hubcore.mode;

import fr.hubcore.HubCore;

/**
 * Mode Hardcore (monde normal). La logique de ban a la mort arrive a l'etape 2 :
 * elle ne devra s'appliquer que si ownsWorld(monde) est vrai.
 */
public final class HardcoreMode extends BaseMode {

    public HardcoreMode(HubCore plugin) {
        super(plugin, "hardcore");
    }

    @Override
    public boolean keepPositionOnRejoin() {
        return true; // un survivant qui se reconnecte reste dans son monde
    }

    @Override
    public boolean restorePosition() {
        return true; // retour du Hub = on reapparait la ou on etait
    }
}
