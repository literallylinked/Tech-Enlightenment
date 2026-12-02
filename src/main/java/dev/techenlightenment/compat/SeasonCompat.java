package dev.techenlightenment.compat;

import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.Locale;

public final class SeasonCompat {
    private SeasonCompat() {
    }

    public static boolean isAvailable() {
        return ModList.get().isLoaded("sereneseasons");
    }

    public static String read(Level level) {
        if (level == null || !ModList.get().isLoaded("sereneseasons")) {
            return "Season mod not found";
        }

        try {
            Class<?> helperClass = Class.forName("sereneseasons.api.season.SeasonHelper");
            Class<?> stateInterface = Class.forName("sereneseasons.api.season.ISeasonState");
            Method stateGetter = helperClass.getMethod("getSeasonState", Level.class);
            Object state = stateGetter.invoke(null, level);
            if (state == null) {
                return "Season data unavailable";
            }
            Object subSeason = stateInterface.getMethod("getSubSeason").invoke(state);
            String raw = subSeason == null ? "" : subSeason.toString();
            return raw.toLowerCase(Locale.ROOT).replace('_', ' ');
        } catch (ReflectiveOperationException | LinkageError exception) {
            return "Season data unavailable";
        }
    }
}
