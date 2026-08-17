package io.github.blackshadowhrd.deathcoords.core;

/** Platform-neutral details of a player's death location. */
public record DeathLocation(int x, int y, int z, String dimension) {
    public String coordinatesText() {
        return x + ", " + y + ", " + z;
    }

    public String clipboardText() {
        return x + " " + y + " " + z;
    }

    public String plainTextMessage() {
        return "You died at " + coordinatesText() + " in the " + dimension + ".";
    }
}
