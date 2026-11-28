package milk.client.module;

public enum Category {
    OPTIMIZER("Optimizer"),
    RENDER("Render"),
    MOVEMENT("Movement"),
    HUD("HUD"),
    AUDIO("Audio"),
    INTERFACE("Interface");

    public final String label;
    Category(String label) { this.label = label; }
}
