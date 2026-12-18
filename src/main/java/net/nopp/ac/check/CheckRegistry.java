package net.nopp.ac.check;

import net.nopp.ac.Nopp;
import net.nopp.ac.check.impl.combat.Aim;
import net.nopp.ac.check.impl.combat.AutoClicker;
import net.nopp.ac.check.impl.combat.KillAura;
import net.nopp.ac.check.impl.combat.Reach;
import net.nopp.ac.check.impl.exploit.Crash;
import net.nopp.ac.check.impl.exploit.Flood;
import net.nopp.ac.check.impl.movement.AirSpeed;
import net.nopp.ac.check.impl.movement.Bhop;
import net.nopp.ac.check.impl.movement.Fly;
import net.nopp.ac.check.impl.movement.VerticalMotion;
import net.nopp.ac.check.impl.movement.GroundSpoof;
import net.nopp.ac.check.impl.movement.Jesus;
import net.nopp.ac.check.impl.movement.NoFall;
import net.nopp.ac.check.impl.movement.Scaffold;
import net.nopp.ac.check.impl.movement.SpeedA;
import net.nopp.ac.check.impl.movement.SpeedB;
import net.nopp.ac.check.impl.movement.Step;
import net.nopp.ac.check.impl.movement.Strafe;
import net.nopp.ac.check.impl.movement.VClip;
import net.nopp.ac.check.impl.movement.Velocity;
import net.nopp.ac.check.impl.player.BadPackets;
import net.nopp.ac.check.impl.player.FastBreak;
import net.nopp.ac.check.impl.player.FastPlace;
import net.nopp.ac.check.impl.player.Timer;
import net.nopp.ac.data.PlayerData;

import java.util.ArrayList;
import java.util.List;

/**
 * Instantiates every check for a player. Each check instance holds that
 * player's violation level, so one is created per player.
 */
public final class CheckRegistry {

    private CheckRegistry() {
    }

    public static List<Check> create() {
        List<Check> out = new ArrayList<Check>();
        out.add(new SpeedA());
        out.add(new SpeedB());
        out.add(new Fly());
        out.add(new NoFall());
        out.add(new Velocity());
        out.add(new Step());
        out.add(new Scaffold());
        out.add(new VClip());
        out.add(new Jesus());
        out.add(new Strafe());
        out.add(new GroundSpoof());
        out.add(new Reach());
        out.add(new Aim());
        out.add(new KillAura());
        out.add(new AutoClicker());
        out.add(new BadPackets());
        out.add(new Timer());
        out.add(new FastBreak());
        out.add(new FastPlace());
        out.add(new AirSpeed());
        out.add(new VerticalMotion());
        out.add(new Bhop());
        out.add(new Crash());
        out.add(new Flood());
        return out;
    }

    /** Convenience for tests/commands: find one check type on a player. */
    public static <T extends Check> T find(PlayerData data, Class<T> type) {
        for (Check c : data.checks().values()) {
            if (type.isInstance(c)) return type.cast(c);
        }
        return null;
    }
}
