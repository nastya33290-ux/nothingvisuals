package nothing.system.nothingvisuals.module;

public enum Category {
    RENDER("Render"),
    UTILITS("Utilits"),
    PLAYER("Player"),
    HUD("HUD");

    private final String label;
    Category(String label) { this.label = label; }
    public String label() { return label; }
    public String letter() { return label.substring(0, 1); }
}
