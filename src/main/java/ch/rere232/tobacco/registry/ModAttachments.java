package ch.rere232.tobacco.registry;

import java.util.function.Supplier;

import ch.rere232.tobacco.TobaccoMod;
import ch.rere232.tobacco.alcohol.AlcoholData;
import ch.rere232.tobacco.nicotine.NicotineData;
import ch.rere232.tobacco.world.PlayerStats;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private ModAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, TobaccoMod.MODID);

    /** Nicotine, tolerance, dependency and lung health. Survives death; the short-term gauge is reset on respawn. */
    public static final Supplier<AttachmentType<NicotineData>> NICOTINE = ATTACHMENTS.register("nicotine",
            () -> AttachmentType.builder(NicotineData::new).serialize(NicotineData.CODEC).copyOnDeath().build());
    /** Blood alcohol, tolerance, dependency and liver health. */
    public static final Supplier<AttachmentType<AlcoholData>> ALCOHOL = ATTACHMENTS.register("alcohol",
            () -> AttachmentType.builder(AlcoholData::new).serialize(AlcoholData.CODEC).copyOnDeath().build());
    /** Collections and counters for advancements. */
    public static final Supplier<AttachmentType<PlayerStats>> STATS = ATTACHMENTS.register("stats",
            () -> AttachmentType.builder(PlayerStats::new).serialize(PlayerStats.CODEC).copyOnDeath().build());
}
