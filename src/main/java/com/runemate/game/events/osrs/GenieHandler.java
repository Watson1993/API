package com.runemate.game.events.osrs;

import static com.runemate.game.api.hybrid.local.hud.interfaces.InterfaceComponent.Type.CONTAINER;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.*;
import com.runemate.game.api.hybrid.entities.*;
import com.runemate.game.api.hybrid.local.hud.interfaces.*;
import com.runemate.game.api.hybrid.net.*;
import com.runemate.game.api.hybrid.region.*;
import com.runemate.game.api.osrs.local.hud.interfaces.*;
import com.runemate.game.api.script.*;
import com.runemate.game.events.*;
import lombok.extern.log4j.*;
import java.util.regex.Pattern;

@Log4j2
public class GenieHandler extends GameEventHandler {

    private static final int MAX_FAILURES = 10;
    
    private static final Pattern NEGATE_GENIE_NAME = Pattern.compile("^(?!Genie).+$");

    private Npc genie;
    private SpriteItem lamp;
    private String skill;
    private int failures = 0;

    @Override
    public GameEvents.GameEvent getAPIEventInstance() {
        return GameEvents.Universal.GENIE_HANDLER;
    }

    @Override
    public boolean isValid() {
        if (failures >= MAX_FAILURES) {
            disable();
            return false;
        }
        if ((skill = OpenAccountDetails.getLampSkill()) == null) {
            return false;
        }
        Player player = Players.getLocal();
        if (player == null || player.isMoving() || Bank.isOpen() || GrandExchange.isOpen() || Trade.isOpen()) {
            return false;
        }
        lamp = Inventory.newQuery().names("Lamp").actions("Rub").results().first();
<<<<<<< HEAD
        if (lamp != null && Npcs.newQuery().names(NEGATE_GENIE_NAME).actions("Attack").targeting(local).results().isEmpty()) {
=======
        if (lamp != null && Npcs.newQuery().names(NEGATE_GENIE_NAME).actions("Attack").targeting(player).results().isEmpty()) {
>>>>>>> 8f5be7ea8894989e6cca4c3d7fa4298f3eff1eba
            return true;
        }
        genie = Npcs.newQuery().levels(0).names("Genie").reachableFrom(player).visible().targeting(player).results().first();
        return genie != null && lamp == null;
    }

    @Override
    public void run() {
        final Player local = Players.getLocal();
        if (local == null) {
            return;
        }
        final var selectedItem = Inventory.getSelectedItem();
        if (selectedItem != null) {
            log.debug("Deselecting item: " + selectedItem);
            if (selectedItem.click()) {
                Execution.delayWhile(() -> Inventory.getSelectedItem() != null, 1200, 2400);
            }
            return;
        }
        final var selectedSpell = Magic.getSelected();
        if (selectedSpell != null) {
            log.debug("Deselecting spell: " + selectedSpell);
            if (selectedSpell.deactivate()) {
                Execution.delayWhile(() -> Magic.getSelected() != null, 1200, 2400);
            }
            return;
        }

        final var cont = ChatDialog.getContinue();
        if (cont != null) {
            log.debug("Continuing dialog");
            if (cont.select()) {
                Execution.delayWhile(() -> ChatDialog.getContinue() != null, 1200, 2400);
            }
            return;
        }

        if (genie != null && genie.interact("Talk-to")) {
            log.debug("Talking to Genie");
            if (!Execution.delayUntil(ChatDialog::isOpen, local::isMoving, 1200, 2400)) {
                failures++;
            }
            return;
        }

        final var confirmComponent = getConfirmationButton();
        if (validateSelection(confirmComponent, skill)) {
            log.debug("Confirming selection");
            if (confirmComponent.click()) {
                if (Execution.delayWhile(confirmComponent::isVisible, 1200, 2400)) {
                    failures = 0;
                } else {
                    failures++;
                }
            }
            return;
        } else if (confirmComponent != null) {
            log.debug("Selecting " + skill);
            final var skillComponent = getSelectorForSkill(skill);
            if (skillComponent != null && skillComponent.click()) {
                if (!Execution.delayUntil(() -> validateSelection(getConfirmationButton(), skill), 1200, 2400)) {
                    failures++;
                }
            }
            return;
        }


        if (lamp != null) {
            log.debug("Rubbing lamp");
            if (lamp.interact("Rub")) {
                if (!Execution.delayUntil(() -> getConfirmationButton() != null, 1200, 2400)) {
                    failures++;
                }
            }
        }
    }

    private InterfaceComponent getSelectorForSkill(final String skill) {
        return Interfaces.newQuery().containers(240).types(CONTAINER).actions(skill).results().first();
    }

    private String getConfirmationTextFor(final String skill) {
        return "Confirm: " + skill;
    }

    private InterfaceComponent getConfirmationButton() {
        return Interfaces.getAt(240, 26, 0);
    }

    private boolean validateSelection(final InterfaceComponent component, final String skill) {
        return component != null && getConfirmationTextFor(skill).equals(component.getText());
    }
}
