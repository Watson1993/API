package com.runemate.game.events.osrs;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.net.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import com.runemate.game.api.script.*;
import com.runemate.game.events.*;
import lombok.*;

@CustomLog
public class GenieHandler extends GameEventHandler {

    private Npc genie;
    private SpriteItem lamp;

    @Override
    public GameEvents.GameEvent getAPIEventInstance() {
        return GameEvents.Universal.GENIE_HANDLER;
    }

    @Override
    public boolean isValid() {
        if (OpenAccountDetails.getLampSkill() == null) {
            return false;
        }
        final var player = Players.getLocal();
        if (player == null || player.isMoving(

        ) || Bank.isOpen() || GrandExchange.isOpen() || Trade.isOpen()) {
            return false;
        }
        lamp = Inventory.newQuery().names("Lamp").actions("Rub").results().first();
        if (lamp != null) {
            return true;
        }
        genie = Npcs.newQuery().levels(0).names("Genie").reachableFrom(player).visible().targeting(player).results().first();
        return genie != null;
    }

    @Override
    public void run() {
        final Player local = Players.getLocal();
        if (local == null) {
            return;
        }
        final var selectedItem = Inventory.getSelectedItem();
        if (selectedItem != null) {
            log.fine("[GenieHandler] Deselecting item: " + selectedItem);
            if (selectedItem.click()) {
                Execution.delayWhile(() -> Inventory.getSelectedItem() != null, 1200, 2400);
            }
            return;
        }
        final var selectedSpell = Magic.getSelected();
        if (selectedSpell != null) {
            log.fine("[GenieHandler] Deselecting spell: " + selectedSpell);
            if (selectedSpell.deactivate()) {
                Execution.delayWhile(() -> Magic.getSelected() != null, 1200, 2400);
            }
            return;
        }

        final var cont = ChatDialog.getContinue();
        if (cont != null) {
            log.fine("[GenieHandler] Continuing dialog");
            if (cont.select()) {
                Execution.delayWhile(() -> ChatDialog.getContinue() != null, 1200, 2400);
            }
            return;
        }

        if (genie != null && genie.interact("Talk-to")) {
            log.fine("[GenieHandler] Talking to Genie");
            Execution.delayUntil(ChatDialog::isOpen, local::isMoving, 1200, 2400);
            return;
        }

        final var component = getSkillSelectorComponent();
        if (component != null) {
            log.fine("[GenieHandler] Selecting skill " + OpenAccountDetails.getLampSkill());
            final var sub = component.newQuery().actions(OpenAccountDetails.getLampSkill()).results().first();
            //TODO
        }

        if (lamp != null) {
            log.fine("[GenieHandler] Rubbing lamp");
            if (lamp.interact("Rub")) {
                Execution.delayUntil(this::isSkillSelectorOpen, 1200, 2400);
            }
        }
    }

    private InterfaceComponent getSkillSelectorComponent() {
        return null;
    }

    private boolean isSkillSelectorOpen() {
        return getSkillSelectorComponent() != null;
    }
}
