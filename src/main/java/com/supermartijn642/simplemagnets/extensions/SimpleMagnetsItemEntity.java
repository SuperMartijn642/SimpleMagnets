package com.supermartijn642.simplemagnets.extensions;

/**
 * Created 22/02/2023 by SuperMartijn642
 */
public interface SimpleMagnetsItemEntity {

    boolean simplemagnetsCanBePickedUp();

    void simplemagnetsMarkDontPickUp();

    void simplemagnetsMarkCanBePickedUp();
}
