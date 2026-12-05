package com.essde342.altmanager;

import net.fabricmc.api.ClientModInitializer;

public final class TriggerAltManager implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AltProfiles.load();
    }
}
