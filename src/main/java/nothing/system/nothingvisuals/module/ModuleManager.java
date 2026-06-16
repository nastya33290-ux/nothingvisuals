package nothing.system.nothingvisuals.module;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import nothing.system.nothingvisuals.module.modules.Fullbright;
import nothing.system.nothingvisuals.module.modules.TimeChanger;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    public static ModuleManager get() { return INSTANCE; }

    private final List<Module> modules = new ArrayList<>();
    private final Path configPath = FabricLoader.getInstance().getConfigDir().resolve("nothingvisuals.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private boolean loaded = false;

    private ModuleManager() {
        register(new Fullbright());
        register(new TimeChanger());
        register(new nothing.system.nothingvisuals.module.modules.WatermarkModule());
    }

    public void init() {
        if (loaded) return;
        load();
        loaded = true;
    }

    private void register(Module m) { modules.add(m); }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        List<Module> r = new ArrayList<>();
        for (Module m : modules) if (m.category() == c) r.add(m);
        return r;
    }

    public void load() {
        try {
            if (!Files.exists(configPath)) return;
            String json = Files.readString(configPath);
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) return;
            JsonObject o = root.getAsJsonObject();
            for (Module m : modules) {
                if (o.has(m.name()) && o.get(m.name()).isJsonObject()) {
                    m.fromJson(o.getAsJsonObject(m.name()));
                }
            }
        } catch (IOException ignored) {}
    }

    public void save() {
        JsonObject o = new JsonObject();
        for (Module m : modules) o.add(m.name(), m.toJson());
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, gson.toJson(o));
        } catch (IOException ignored) {}
    }
}
