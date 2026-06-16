package nothing.system.nothingvisuals.module.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Базовая настройка модуля. */
public abstract class Setting<T> {
    private final String name;
    protected T value;
    protected final T defaultValue;

    public Setting(String name, T defaultValue) {
        this.name = name;
        this.value = defaultValue;
        this.defaultValue = defaultValue;
    }

    public String getName() { return name; }
    public T getValue()     { return value; }
    public void setValue(T v) { this.value = v; }
    public T getDefault()   { return defaultValue; }

    public abstract JsonElement toJson();
    public abstract void fromJson(JsonElement el);

    public static class Bool extends Setting<Boolean> {
        public Bool(String name, boolean def) { super(name, def); }
        @Override public JsonElement toJson() { return new JsonPrimitive(value); }
        @Override public void fromJson(JsonElement el) { if (el != null && el.isJsonPrimitive()) value = el.getAsBoolean(); }
    }

    public static class Slider extends Setting<Double> {
        private final double min, max, step;
        public Slider(String name, double def, double min, double max, double step) {
            super(name, def); this.min = min; this.max = max; this.step = step;
        }
        public double getMin()  { return min; }
        public double getMax()  { return max; }
        public double getStep() { return step; }
        @Override public void setValue(Double v) { super.setValue(Math.max(min, Math.min(max, v))); }
        @Override public JsonElement toJson() { return new JsonPrimitive(value); }
        @Override public void fromJson(JsonElement el) { if (el != null && el.isJsonPrimitive()) setValue(el.getAsDouble()); }
    }

    /** Мультивыбор из списка опций (чипсы). value = выбранные подписи. */
    public static class Selector extends Setting<Set<String>> {
        private final List<String> options;
        public Selector(String name, List<String> options, String... selected) {
            super(name, new LinkedHashSet<>(List.of(selected)));
            this.options = new ArrayList<>(options);
        }
        public List<String> options() { return options; }
        public boolean isSelected(String opt) { return value.contains(opt); }
        public void toggleOption(String opt) {
            if (value.contains(opt)) value.remove(opt); else value.add(opt);
        }
        @Override public JsonElement toJson() {
            JsonArray arr = new JsonArray();
            for (String s : value) arr.add(s);
            return arr;
        }
        @Override public void fromJson(JsonElement el) {
            if (el != null && el.isJsonArray()) {
                value.clear();
                el.getAsJsonArray().forEach(e -> value.add(e.getAsString()));
            }
        }
    }
}
