package net.nopp.ac.command;

import net.nopp.ac.Nopp;
import net.nopp.ac.check.Check;
import net.nopp.ac.check.CheckRegistry;
import net.nopp.ac.data.PlayerData;
import net.nopp.ac.util.ServerLag;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * /nopp admin command.
 */
public final class NoppCommand implements TabExecutor {

    private static final String P = ChatColor.DARK_GRAY + "[" + ChatColor.RED + "Nopp" + ChatColor.DARK_GRAY + "] ";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }
        if (!sender.hasPermission("nopp.admin")
                && !(args[0].equalsIgnoreCase("scan") && args.length == 1 && sender instanceof Player)) {
            sender.sendMessage(P + ChatColor.RED + "You do not have permission to manage the anticheat.");
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "alerts": {
                Nopp.get().config().alerts = !Nopp.get().config().alerts;
                sender.sendMessage(P + "Alerts " + (Nopp.get().config().alerts ? ChatColor.GREEN + "on" : ChatColor.RED + "off") + ChatColor.GRAY + ".");
                return true;
            }
            case "scan": {
                // /nopp scan                  -> toggle yourself (a player chooses to be scanned)
                // /nopp scan <player>         -> admin: enable scanning for that player
                // /nopp scan on|off <player>  -> admin: set scanning for that player
                Player target = null;
                boolean toggle = false, on = true;
                if (args.length >= 2) {
                    if ((args[1].equalsIgnoreCase("on") || args[1].equalsIgnoreCase("off")) && args.length >= 3) {
                        target = Bukkit.getPlayerExact(args[2]);
                        on = args[1].equalsIgnoreCase("on");
                    } else {
                        target = Bukkit.getPlayerExact(args[1]);
                        on = true;
                    }
                } else if (sender instanceof Player) {
                    target = (Player) sender;
                    toggle = true;
                }
                if (target == null) {
                    sender.sendMessage(P + ChatColor.RED + "Player not found. Usage: /nopp scan [player] | /nopp scan on|off <player>");
                    return true;
                }
                if (target != sender && !sender.hasPermission("nopp.admin")) {
                    sender.sendMessage(P + ChatColor.RED + "You can only toggle your own scanning.");
                    return true;
                }
                PlayerData targetData = Nopp.get().data().get(target);
                boolean now = toggle ? !targetData.scanned : on;
                Nopp.get().data().setScanned(target, now);
                sender.sendMessage(P + target.getName() + " scanning " + (now ? ChatColor.GREEN + "on" : ChatColor.RED + "off")
                        + ChatColor.GRAY + " (now " + (now ? "monitored" : "not monitored") + " by Nopp).");
                if (target != sender) target.sendMessage(P + "You are now " + (now ? ChatColor.GREEN + "monitored" : ChatColor.RED + "not monitored")
                        + ChatColor.GRAY + " by Nopp.");
                return true;
            }
            case "info": {
                sender.sendMessage(P + ChatColor.GRAY + "Server " + net.nopp.ac.util.Version.releaseName()
                        + " | TPS " + String.format("%.1f", ServerLag.get().tps())
                        + " | tracked " + Nopp.get().data().size());
                return true;
            }
            case "checks": {
                Player target = args.length > 1 ? Bukkit.getPlayerExact(args[1]) : null;
                PlayerData data = target != null ? Nopp.get().data().get(target) : null;
                sender.sendMessage(P + ChatColor.GOLD + "Checks" + (data == null ? "" : " (" + target.getName() + ")") + ":");
                for (Check c : (data != null ? data.checks().values() : (List<Check>) (List<?>) java.util.Collections.emptyList())) {
                    sender.sendMessage(ChatColor.GRAY + "  " + c.name() + " (" + c.type() + ") x" + c.totalFlags() + " (vl " + (int) c.vl() + ")");
                }
                if (data == null) {
                    for (Check c : CheckRegistry.create()) {
                        sender.sendMessage(ChatColor.GRAY + "  " + c.name() + " (" + c.type() + ")");
                    }
                }
                return true;
            }
            case "reset": {
                if (args.length < 2) {
                    sender.sendMessage(P + "Usage: /nopp reset <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(P + ChatColor.RED + "Player not found.");
                    return true;
                }
                PlayerData data = Nopp.get().data().get(target);
                if (data != null) {
                    for (Check c : data.checks().values()) c.reset();
                }
                sender.sendMessage(P + "Reset " + target.getName() + ChatColor.GRAY + ".");
                return true;
            }
            case "reload": {
                Nopp.get().config().load();
                for (PlayerData data : Nopp.get().data().all()) {
                    data.checks().clear();
                    for (Check c : CheckRegistry.create()) data.checks().put(c.key(), c);
                }
                sender.sendMessage(P + ChatColor.GREEN + "Configuration reloaded.");
                return true;
            }
            case "setback": {
                if (args.length < 2) {
                    sender.sendMessage(P + "Usage: /nopp setback <player>");
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                PlayerData data = target != null ? Nopp.get().data().get(target) : null;
                if (data == null) {
                    sender.sendMessage(P + ChatColor.RED + "Player not found.");
                    return true;
                }
                Nopp.get().movement().setback(data, null);
                sender.sendMessage(P + "Setback " + target.getName() + ChatColor.GRAY + ".");
                return true;
            }
            case "debug": {
                Player target = args.length > 1 ? Bukkit.getPlayerExact(args[1])
                        : (sender instanceof Player ? (Player) sender : null);
                if (target == null) {
                    sender.sendMessage(P + ChatColor.RED + "Usage: /nopp debug <player>");
                    return true;
                }
                PlayerData d = Nopp.get().data().get(target);
                if (d == null) {
                    sender.sendMessage(P + ChatColor.RED + "No data for " + target.getName() + ".");
                    return true;
                }
                PlayerData.MoveData m = d.move();
                net.nopp.ac.util.ServerLag lag = net.nopp.ac.util.ServerLag.get();
                boolean flying;
                try {
                    flying = target.isFlying();
                } catch (Throwable t) {
                    flying = false;
                }
                sender.sendMessage(P + ChatColor.GOLD + "Debug " + target.getName());
                sender.sendMessage(ChatColor.GRAY + "  ticks=" + d.ticks() + " moveTick=" + m.moveTick
                        + " checks=" + d.checks().size()
                        + " TPS=" + String.format("%.1f", lag.tps())
                        + " ping=" + String.format("%.0f", d.connection().ping) + "ms");
                sender.sendMessage(ChatColor.GRAY + "  gm=" + target.getGameMode()
                        + " allowFlight=" + target.getAllowFlight()
                        + " flying=" + flying
                        + " vehicle=" + target.isInsideVehicle());
                sender.sendMessage(ChatColor.GRAY + "  ground=" + m.onGround + "/" + m.lastOnGround
                        + " air=" + m.airTicks + " simAir=" + m.simAirTicks
                        + " horiz=" + String.format("%.3f", m.horizDelta)
                        + " vert=" + String.format("%.3f", m.vertDelta)
                        + " simY=" + String.format("%.3f", m.simMotionY));
                sender.sendMessage(ChatColor.GRAY + "  tel=" + m.teleportTicks + " vel=" + m.velocityTicks
                        + " water=" + m.waterTicks + " web=" + m.webTicks + " slime=" + m.slimeTicks
                        + " pos=" + target.getLocation().getBlockX() + ","
                        + target.getLocation().getBlockY() + ","
                        + target.getLocation().getBlockZ());
                return true;
            }
            default:
                help(sender);
                return true;
        }
    }

    private void help(CommandSender sender) {
        sender.sendMessage(P + ChatColor.GOLD + "Nopp anticheat");
        sender.sendMessage(ChatColor.GRAY + "  /nopp alerts - toggle alerts");
        sender.sendMessage(ChatColor.GRAY + "  /nopp info - server version, TPS, tracked players");
        sender.sendMessage(ChatColor.GRAY + "  /nopp checks [player] - list checks");
        sender.sendMessage(ChatColor.GRAY + "  /nopp reset <player> - reset a player's violations");
        sender.sendMessage(ChatColor.GRAY + "  /nopp setback <player> - pull a player back");
        sender.sendMessage(ChatColor.GRAY + "  /nopp debug <player> - show live exemption/state diagnostics");
        sender.sendMessage(ChatColor.GRAY + "  /nopp reload - reload config.yml");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<String>();
        if (args.length == 1) {
            for (String s : new String[]{"alerts", "info", "checks", "reset", "setback", "debug", "reload"}) {
                if (s.startsWith(args[0].toLowerCase())) out.add(s);
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("reset") || args[0].equalsIgnoreCase("setback") || args[0].equalsIgnoreCase("debug"))) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) out.add(p.getName());
            }
        }
        return out;
    }
}
