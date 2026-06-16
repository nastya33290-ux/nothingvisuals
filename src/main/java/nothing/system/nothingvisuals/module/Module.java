package nothing.system.nothingvisuals.module;

import com.google.gson.JsonObject;
import nothing.system.nothingvisuals.module.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final Category category;
    private boolean enabled = false;
    protected final List<Setting<?>> settings = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public String name()           { return name; }
    public Category category()     { return category; }
    public boolean enabled()       { return enabled; }
    public List<Setting<?>> settings() { return settings; }
    public boolean hasSettings()   { return !settings.isEmpty(); }

    public final void toggle() { setEnabled(!enabled); }
    public final void setEnabled(boolean v) {
        if (this.enabled == v) return;
        this.enabled = v;
        if (v) onEnable(); else onDisable();
    }

    protected void onEnable()  {}
    protected void onDisable() {}

    /** Вызывается каждый клиентский тик когда модуль включён. */
    public void onTick() {}

    public JsonObject toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("enabled", enabled);
        JsonObject s = new JsonObject();
        for (Setting<?> set : settings) s.add(set.getName(), set.toJson());
        o.add("settings", s);
        return o;
    }

    public void fromJson(JsonObject o) {
        if (o == null) return;
        if (o.has("enabled")) setEnabled(o.get("enabled").getAsBoolean());
        if (o.has("settings") && o.get("settings").isJsonObject()) {
            JsonObject s = o.getAsJsonObject("settings");
            for (Setting<?> set : settings) if (s.has(set.getName())) set.fromJson(s.get(set.getName()));
        }
    }
}
