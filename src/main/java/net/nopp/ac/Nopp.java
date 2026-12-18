package net.nopp.ac;

import net.nopp.ac.config.ConfigManager;
import net.nopp.ac.manager.AlertManager;
import net.nopp.ac.manager.DataManager;
import net.nopp.ac.manager.ExemptManager;
import net.nopp.ac.manager.PunishManager;
import net.nopp.ac.processor.ActionProcessor;
import net.nopp.ac.processor.CombatProcessor;
import net.nopp.ac.processor.ConnectionProcessor;
import net.nopp.ac.processor.MovementProcessor;
import net.nopp.ac.processor.RotationProcessor;

/**
 * Static service context. Mirrors the plugin instance so checks and
 * processors can reach the managers without passing them around.
 */
public final class Nopp {

    private static Nopp instance;

    private final NoppPlugin plugin;
    private final ConfigManager config;
    private final DataManager data = new DataManager();
    private final AlertManager alert;
    private final PunishManager punish;
    private final ExemptManager exempt;
    private final MovementProcessor movement;
    private final RotationProcessor rotation = new RotationProcessor();
    private final CombatProcessor combat = new CombatProcessor();
    private final ActionProcessor action = new ActionProcessor();
    private final ConnectionProcessor connection = new ConnectionProcessor();

    public Nopp(NoppPlugin plugin) {
        this.plugin = plugin;
        this.config = new ConfigManager(plugin);
        this.alert = new AlertManager(config);
        this.punish = new PunishManager(config);
        this.exempt = new ExemptManager(config);
        this.movement = new MovementProcessor(this);
        instance = this;
    }

    public NoppPlugin plugin() {
        return plugin;
    }

    public ConfigManager config() {
        return config;
    }

    public DataManager data() {
        return data;
    }

    public AlertManager alert() {
        return alert;
    }

    public PunishManager punish() {
        return punish;
    }

    public ExemptManager exempt() {
        return exempt;
    }

    public MovementProcessor movement() {
        return movement;
    }

    public RotationProcessor rotation() {
        return rotation;
    }

    public CombatProcessor combat() {
        return combat;
    }

    public ActionProcessor action() {
        return action;
    }

    public ConnectionProcessor connection() {
        return connection;
    }

    public static Nopp get() {
        return instance;
    }
}
