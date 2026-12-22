package dev.rylex.gmaddons.client.tag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;

record Gate(List<ResourceLocation> advancements, Require require, String stage) {
    static final Gate NONE = new Gate(List.of(), Require.ALL, null);

    enum Require {
        ALL,
        ANY
    }

    static List<ResourceLocation> ids(String text) {
        List<ResourceLocation> ids = new ArrayList<>();
        if (text == null) {
            return ids;
        }
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            ResourceLocation id = ResourceLocation.tryParse(trimmed);
            if (id == null) {
                throw new IllegalArgumentException("advancement is not a valid id: \"" + trimmed + "\"");
            }
            if (!ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids;
    }

    boolean isEmpty() {
        return advancements.isEmpty() && stage == null;
    }

    List<ResourceLocation> missing(Predicate<ResourceLocation> done) {
        List<ResourceLocation> missing = new ArrayList<>();
        for (ResourceLocation id : advancements) {
            if (!done.test(id)) {
                missing.add(id);
            }
        }
        return require == Require.ANY && missing.size() < advancements.size() ? List.of() : missing;
    }
}
