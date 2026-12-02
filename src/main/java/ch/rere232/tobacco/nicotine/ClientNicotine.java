package ch.rere232.tobacco.nicotine;

import ch.rere232.tobacco.network.SyncNicotinePayload;

/** Client-side mirror of the synced values. Plain fields: safe to load on a dedicated server. */
public final class ClientNicotine {
    private ClientNicotine() {}

    private static SyncNicotinePayload last = new SyncNicotinePayload(0, 0, false, false, 0, 0, false, false);

    public static void set(SyncNicotinePayload payload) {
        last = payload;
    }

    public static float nicotine() { return last.nicotine(); }
    public static int stage() { return last.stage(); }
    public static boolean withdrawal() { return last.withdrawal(); }
    public static boolean craving() { return last.craving(); }
    public static float bac() { return last.bac(); }
    public static int alcoholStage() { return last.alcoholStage(); }
    public static boolean alcoholWithdrawal() { return last.alcoholWithdrawal(); }
    public static boolean coma() { return last.coma(); }
}
