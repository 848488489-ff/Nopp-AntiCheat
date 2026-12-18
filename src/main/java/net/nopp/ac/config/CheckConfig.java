package net.nopp.ac.config;

/**
 * Per-check configuration values.
 */
public final class CheckConfig {

    public final boolean enabled;
    public final double maxVl;
    public final double buffer;
    public final boolean setback;
    public final boolean punish;
    public final double decay;

    public CheckConfig(boolean enabled, double maxVl, double buffer, boolean setback, boolean punish, double decay) {
        this.enabled = enabled;
        this.maxVl = maxVl;
        this.buffer = buffer;
        this.setback = setback;
        this.punish = punish;
        this.decay = decay;
    }

    public static CheckConfig defaults() {
        return new CheckConfig(true, 20, 5, true, true, 4);
    }
}
