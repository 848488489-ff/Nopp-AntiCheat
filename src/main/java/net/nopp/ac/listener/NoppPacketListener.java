package net.nopp.ac.listener;

import com.github.retrooper.packetevents.event.SimplePacketListenerAbstract;
import com.github.retrooper.packetevents.event.simple.PacketPlayReceiveEvent;
import com.github.retrooper.packetevents.event.simple.PacketPlaySendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Client;
import com.github.retrooper.packetevents.protocol.packettype.PacketType.Play.Server;
import com.github.retrooper.packetevents.protocol.player.DiggingAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientEntityAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity.InteractAction;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerBlockPlacement;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerDigging;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPosition;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerPositionAndRotation;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityVelocity;
import net.nopp.ac.Nopp;
import net.nopp.ac.check.Check;
import net.nopp.ac.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Routes PacketEvents packets into the processors and checks.
 */
public final class NoppPacketListener extends SimplePacketListenerAbstract {

    public NoppPacketListener() {
    }

    @Override
    public void onPacketPlayReceive(PacketPlayReceiveEvent event) {
        PlayerData data = dataOf(event.getUser().getUUID());
        if (data == null) return;
        if (!data.scanned) return; // anticheat is disabled by default: only opted-in (nopp mode) players are scanned
        if (data.clientVersion() == null) {
            try {
                data.setClientVersion(event.getUser().getClientVersion());
            } catch (Throwable ignored) {
            }
        }

        Client type = event.getPacketType();
        try {
            if (type == Client.PLAYER_POSITION_AND_ROTATION) {
                WrapperPlayClientPlayerPositionAndRotation w = new WrapperPlayClientPlayerPositionAndRotation(event);
                handleMove(data, w.getPosition().getX(), w.getPosition().getY(), w.getPosition().getZ(),
                        w.getYaw(), w.getPitch(), w.isOnGround(), true, true);
            } else if (type == Client.PLAYER_POSITION) {
                WrapperPlayClientPlayerPosition w = new WrapperPlayClientPlayerPosition(event);
                handleMove(data, w.getPosition().getX(), w.getPosition().getY(), w.getPosition().getZ(),
                        0, 0, w.isOnGround(), true, false);
            } else if (type == Client.PLAYER_ROTATION) {
                WrapperPlayClientPlayerRotation w = new WrapperPlayClientPlayerRotation(event);
                handleMove(data, 0, 0, 0, w.getYaw(), w.getPitch(), w.isOnGround(), false, true);
            } else if (type == Client.PLAYER_FLYING) {
                WrapperPlayClientPlayerFlying w = new WrapperPlayClientPlayerFlying(event);
                handleMove(data, 0, 0, 0, 0, 0, w.isOnGround(), false, false);
            } else if (type == Client.INTERACT_ENTITY) {
                WrapperPlayClientInteractEntity w = new WrapperPlayClientInteractEntity(event);
                if (w.getAction() == InteractAction.ATTACK) {
                    Nopp.get().combat().onAttack(data, w.getEntityId());
                } else {
                    Nopp.get().action().onInteract(data);
                }
            } else if (type == Client.ANIMATION) {
                Nopp.get().combat().onSwing(data);
                Nopp.get().action().onAnimation(data);
            } else if (type == Client.ENTITY_ACTION) {
                WrapperPlayClientEntityAction w = new WrapperPlayClientEntityAction(event);
                handleEntityAction(data, w);
            } else if (type == Client.PLAYER_BLOCK_PLACEMENT) {
                WrapperPlayClientPlayerBlockPlacement w = new WrapperPlayClientPlayerBlockPlacement(event);
                PlayerData.ActionData a = data.action();
                a.lastPlaceX = w.getBlockPosition().getX();
                a.lastPlaceY = w.getBlockPosition().getY();
                a.lastPlaceZ = w.getBlockPosition().getZ();
                Nopp.get().action().onPlace(data);
            } else if (type == Client.PLAYER_DIGGING) {
                WrapperPlayClientPlayerDigging w = new WrapperPlayClientPlayerDigging(event);
                DiggingAction a = w.getAction();
                if (a == DiggingAction.START_DIGGING) Nopp.get().action().onDigStart(data);
                else if (a == DiggingAction.FINISHED_DIGGING) Nopp.get().action().onDig(data);
                else if (a == DiggingAction.RELEASE_USE_ITEM || a == DiggingAction.CANCEL_USE_ITEM) {
                    Nopp.get().action().setUsingItem(data, false);
                }
            } else if (type == Client.USE_ITEM) {
                Nopp.get().action().setUsingItem(data, true);
            } else if (type == Client.CLICK_WINDOW) {
                Nopp.get().action().setInventoryOpen(data, true);
            } else if (type == Client.CLOSE_WINDOW) {
                Nopp.get().action().setInventoryOpen(data, false);
            } else if (type == Client.KEEP_ALIVE) {
                Nopp.get().connection().onKeepAlive(data, System.nanoTime());
            }
        } catch (Throwable ignored) {
        }

        for (Check check : data.checks().values()) {
            try {
                check.handlePacket(data, event);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onPacketPlaySend(PacketPlaySendEvent event) {
        PlayerData data = dataOf(event.getUser().getUUID());
        if (data == null) return;
        Server type = event.getPacketType();
        try {
            if (type == Server.PLAYER_POSITION_AND_LOOK) {
                Nopp.get().movement().onServerTeleport(data);
            } else if (type == Server.ENTITY_VELOCITY) {
                WrapperPlayServerEntityVelocity w = new WrapperPlayServerEntityVelocity(event);
                Player p = data.player();
                if (p != null && w.getEntityId() == p.getEntityId()) {
                    Nopp.get().movement().applyVelocity(data,
                            w.getVelocity().getX(), w.getVelocity().getY(), w.getVelocity().getZ());
                }
            }
        } catch (Throwable ignored) {
        }
        for (Check check : data.checks().values()) {
            try {
                check.handlePacket(data, event);
            } catch (Throwable ignored) {
            }
        }
    }

    private void handleMove(PlayerData data, double x, double y, double z,
                            float yaw, float pitch, boolean ground, boolean hasPos, boolean hasRot) {
        PlayerData.MoveData m = data.move();
        if (hasRot) {
            // Only update the position when the packet actually moved, otherwise keep the last.
            double cx = hasPos ? x : m.x;
            double cy = hasPos ? y : m.y;
            double cz = hasPos ? z : m.z;
            Nopp.get().rotation().handleRotation(data, yaw, pitch);
            Nopp.get().movement().handleMove(data, cx, cy, cz, hasPos, hasRot, ground);
        } else {
            Nopp.get().movement().handleMove(data, x, y, z, hasPos, hasRot, ground);
        }
    }

    private void handleEntityAction(PlayerData data, WrapperPlayClientEntityAction w) {
        switch (w.getAction()) {
            case START_SPRINTING:
                Nopp.get().action().setSprinting(data, true);
                break;
            case STOP_SPRINTING:
                Nopp.get().action().setSprinting(data, false);
                break;
            case START_SNEAKING:
                Nopp.get().action().setSneaking(data, true);
                break;
            case STOP_SNEAKING:
                Nopp.get().action().setSneaking(data, false);
                break;
            default:
                break;
        }
    }

    private PlayerData dataOf(UUID uuid) {
        if (uuid == null) return null;
        Player p = Bukkit.getPlayer(uuid);
        if (p == null || !p.isOnline()) return null;
        return Nopp.get().data().get(p);
    }
}
