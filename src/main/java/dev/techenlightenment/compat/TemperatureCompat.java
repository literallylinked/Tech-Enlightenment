package dev.techenlightenment.compat;

import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Locale;

public final class TemperatureCompat {
    private TemperatureCompat() {
    }

    public static boolean isAvailable() {
        return ModList.get().isLoaded("cold_sweat") || ModList.get().isLoaded("toughasnails");
    }

    public static String read(Player player) {
        if (player == null) {
            return "Unavailable";
        }
        if (ModList.get().isLoaded("cold_sweat")) {
            return readColdSweat(player);
        }
        if (ModList.get().isLoaded("toughasnails")) {
            return readToughAsNails(player);
        }
        return "Temperature mod not found";
    }

    private static String readColdSweat(Player player) {
        try {
            Class<?> temperatureClass = Class.forName("com.momosoftworks.coldsweat.api.util.Temperature");
            Class<?> traitClass = Class.forName("com.momosoftworks.coldsweat.api.util.Temperature$Trait");
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object bodyTrait = Enum.valueOf((Class<? extends Enum>) traitClass.asSubclass(Enum.class), "BODY");
            Method getter = temperatureClass.getMethod("get", net.minecraft.world.entity.LivingEntity.class, traitClass);
            Object value = getter.invoke(null, player, bodyTrait);
            if (value instanceof Number number) {
                return String.format(Locale.ROOT, "%.1f °C", number.doubleValue());
            }
        } catch (ReflectiveOperationException | LinkageError exception) {
            return "Cold Sweat data unavailable";
        }
        return "Cold Sweat data unavailable";
    }

    private static String readToughAsNails(Player player) {
        try {
            Class<?> helperClass = Class.forName("toughasnails.api.temperature.TemperatureHelper");
            Method getter = helperClass.getMethod("getTemperatureForPlayer", Player.class);
            Object value = getter.invoke(null, player);
            return value == null
                    ? "Tough As Nails data unavailable"
                    : value.toString().replace('_', ' ');
        } catch (ReflectiveOperationException | LinkageError exception) {
            return "Tough As Nails data unavailable";
        }
    }
}
