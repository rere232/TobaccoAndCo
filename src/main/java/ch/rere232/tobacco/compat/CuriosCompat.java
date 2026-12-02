package ch.rere232.tobacco.compat;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Optional Curios support without a compile-time dependency: checks whether an item of a tag is worn in a curio slot
 * ("mouth" slot for cigarette holders). Falls back to false when Curios is absent or its API changes.
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    private static Boolean present;
    private static Method getInventory;
    private static Method findFirst;

    private static boolean init() {
        if (present != null) return present;
        present = false;
        if (!ModList.get().isLoaded("curios")) return false;
        try {
            Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            getInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
            Class<?> handler = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            findFirst = handler.getMethod("findFirstCurio", Predicate.class);
            present = true;
        } catch (ReflectiveOperationException e) {
            present = false;
        }
        return present;
    }

    public static boolean wears(LivingEntity entity, TagKey<Item> tag) {
        if (!init()) return false;
        try {
            Optional<?> inv = (Optional<?>) getInventory.invoke(null, entity);
            if (inv.isEmpty()) return false;
            Predicate<ItemStack> p = s -> s.is(tag);
            Optional<?> found = (Optional<?>) findFirst.invoke(inv.get(), p);
            return found.isPresent();
        } catch (ReflectiveOperationException | ClassCastException e) {
            return false;
        }
    }
}
