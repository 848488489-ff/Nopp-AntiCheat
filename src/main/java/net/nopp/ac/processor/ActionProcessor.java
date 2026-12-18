package net.nopp.ac.processor;

import net.nopp.ac.data.PlayerData;

/**
 * Tracks entity actions, item usage, block actions and riding state.
 */
public final class ActionProcessor {

    public void setSprinting(PlayerData data, boolean sprinting) {
        data.action().sprinting = sprinting;
    }

    public void setSneaking(PlayerData data, boolean sneaking) {
        data.action().sneaking = sneaking;
    }

    public void setUsingItem(PlayerData data, boolean using) {
        data.action().usingItem = using;
    }

    public void setInventoryOpen(PlayerData data, boolean open) {
        data.action().inventoryOpen = open;
    }

    public void onPlace(PlayerData data) {
        data.action().lastPlaceTick = data.move().moveTick;
        data.action().placeCount++;
    }

    public void onDigStart(PlayerData data) {
        data.action().lastDigStartTick = data.move().moveTick;
    }

    public void onDig(PlayerData data) {
        data.action().lastBreakTick = data.move().moveTick;
    }

    public void onInteract(PlayerData data) {
        data.action().lastInteractTick = data.move().moveTick;
    }

    public void onAnimation(PlayerData data) {
        data.action().lastAnimationTick = data.move().moveTick;
    }

    public void onRiding(PlayerData data, boolean riding) {
        data.action().riding = riding;
    }
}
