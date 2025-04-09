package com.runemate.bot.test.tools;

import com.runemate.game.api.hybrid.cache.configs.EnumDefinition;
import com.runemate.game.api.hybrid.cache.configs.EnumDefinitions;
import com.runemate.game.api.hybrid.entities.definitions.ItemDefinition;
import lombok.Data;
import lombok.extern.log4j.Log4j2;

import java.io.Serializable;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Log4j2(topic = "PotionDumper")
public class PotionDumper {
    private final static int POTION_ENUM_ID = 4826;
    private final static int UNF_POTION_ENUM_ID = 4829;
    private final static Pattern POTION_PATTERN = Pattern.compile("^(?<fullName>(?<shortName>.*)( potion)? ?)\\((?<doses>[1-4])\\)$");
    private final static Pattern WEAPON_POISON_PATTERN = Pattern.compile("^(?<fullName>Weapon poison(\\((\\++)\\))?)$");

    public static void dump() {
        EnumDefinition allPotionsEnum = EnumDefinitions.load(POTION_ENUM_ID);
        if(allPotionsEnum == null) {
            log.error("Unable to load Potion enum");
            return;
        }
        List<Potion> potions = new ArrayList<>();
        for (Serializable value : allPotionsEnum.getValues()) {
            if (value instanceof Integer potionEnumID) {
                EnumDefinition potionEnum = EnumDefinitions.load(potionEnumID);
                if(potionEnum == null) {
                    log.error("Unable to load Potion enum #{}", potionEnumID);
                    continue;
                }
                Potion potion = new Potion();
                for (int key : potionEnum.getKeys()) {
                    if (key <= 0) {
                        // We have no use for 0-dose potions (empty vials) and noted potions
                        continue;
                    }
                    int itemID = potionEnum.getInt(key);
                    ItemDefinition def = ItemDefinition.get(itemID);
                    if (def != null) {
                        Matcher matcher = WEAPON_POISON_PATTERN.matcher(def.getName());
                        if (matcher.find()) {
                            potion.shortName = matcher.group("fullName");
                            potion.fullName = matcher.group("fullName");
                            potion.dosesIDs.put(1, itemID);
                            continue;
                        }
                        matcher = POTION_PATTERN.matcher(def.getName());
                        if (matcher.find()) {
                            String shortName = matcher.group("shortName");
                            String fullName = matcher.group("fullName");
                            if (potion.fullName == null) {
                                potion.fullName = fullName;
                            } else if (!potion.fullName.equals(fullName)) {
                                log.error("Potion full name mismatch between doses : {} and {}", potion.fullName, fullName);
                            }
                            if (potion.shortName == null) {
                                potion.shortName = shortName;
                            } else if (!potion.shortName.equals(shortName)) {
                                log.error("Potion short name mismatch between doses : {} and {}", potion.shortName, shortName);
                            }
                            int doses = Integer.parseInt(matcher.group("doses"));
                            if (doses != key) {
                                log.error("Potion doses mismatch for {} : expected {}, but found {}", fullName, key, doses);
                            }
                            potion.dosesIDs.put(doses, itemID);
                        } else {
                            log.error("Potion name {} does not match the expected pattern", def.getName());
                        }
                    }
                }
                if (potion.fullName != null) {
                    potions.add(potion);
                }
            }
        }
        StringJoiner javaFile = new StringJoiner("\n");
        potions.stream().sorted(Comparator.comparing(Potion::getFullName)).forEach(potion -> javaFile.add(potion.toEnumLine()));
        log.info(javaFile.toString());
    }

    @Data
    private static class Potion {
        String shortName;
        String fullName;
        Map<Integer, Integer> dosesIDs = new HashMap<>();

        String toEnumLine() {
            return String.format("%s(\"%s\", %s),",
                    shortName.toUpperCase(Locale.ROOT)
                            .strip()
                            .replaceAll("\\+", "_P")
                            .replaceAll("_P_P", "_PP")
                            .replaceAll("[ (-]", "_")
                            .replaceAll("[.)']", "")
                            .replaceAll("__", "_")
                    ,
                    fullName,
                    dosesIDs.entrySet().stream()
                            .sorted(Comparator.comparingInt(Map.Entry::getKey))
                            .map(e -> e.getValue().toString())
                            .collect(Collectors.joining(", "))
            );
        }
    }
}
