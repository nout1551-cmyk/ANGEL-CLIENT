package dev.angelclient.mixin;

import dev.angelclient.AngelClient;
import dev.angelclient.AngelConfig;

public final class AngelClientAccessor {
    private AngelClientAccessor() {}
    public static AngelConfig config() { return AngelClient.CONFIG; }
}
