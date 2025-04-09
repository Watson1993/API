package com.runemate.bot.test.validation;

import com.runemate.game.api.hybrid.entities.definitions.ItemDefinition;
import com.runemate.game.api.hybrid.local.Potion;
import lombok.extern.log4j.Log4j2;

@Log4j2(topic = "PotionEnumValidator")
public class PotionEnumValidator {

    public static boolean validate() {
        boolean success = true;
        for (Potion potion : Potion.values()) {
            for (int doses = 1; doses <= potion.getItemIDs().size(); doses++) {
                String name = potion.getName(doses);
                int itemID = potion.getItemID(doses);
                if (name == null || itemID < 0) {
                    success = false;
                    log.error("Error when validating potion {}", potion.name());
                } else {
                    ItemDefinition def = ItemDefinition.get(itemID);
                    if (def == null) {
                        success = false;
                        log.error("Unable to load item definition {}", itemID);
                    } else if (!name.equals(def.getName())) {
                        success = false;
                        log.error("Name error : expected {}, but found {}", name, def.getName());
                    }
                }
            }
        }
        return success;
    }
}
