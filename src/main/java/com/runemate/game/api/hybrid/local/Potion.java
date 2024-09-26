package com.runemate.game.api.hybrid.local;

import lombok.Getter;
import lombok.extern.log4j.Log4j2;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

/**
 * This file was auto-generated, do not edit the enum values manually
 */

@Getter
@Log4j2(topic = "Potion")
public enum Potion {
    AGILITY_MIX("Agility mix", 11463, 11461),
    AGILITY_POTION("Agility potion", 3038, 3036, 3034, 3032),
    ANCIENT_BREW("Ancient brew", 26346, 26344, 26342, 26340),
    ANCIENT_MIX("Ancient mix", 26353, 26350),
    ANTI_POISON_SUPERMIX("Anti-poison supermix", 11475, 11473),
    ANTI_VENOM("Anti-venom", 12911, 12909, 12907, 12905),
    ANTI_VENOM_P("Anti-venom+", 12919, 12917, 12915, 12913),
    ANTIDOTE_P("Antidote+", 5949, 5947, 5945, 5943),
    ANTIDOTE_P_MIX("Antidote+ mix", 11503, 11501),
    ANTIDOTE_PP("Antidote++", 5958, 5956, 5954, 5952),
    ANTIFIRE_MIX("Antifire mix", 11507, 11505),
    ANTIFIRE_POTION("Antifire potion", 2458, 2456, 2454, 2452),
    ANTIPOISON("Antipoison", 179, 177, 175, 2446),
    ANTIPOISON_MIX("Antipoison mix", 11435, 11433),
    ATTACK_MIX("Attack mix", 11431, 11429),
    ATTACK_POTION("Attack potion", 125, 123, 121, 2428),
    BASTION_POTION("Bastion potion", 22470, 22467, 22464, 22461),
    BATTLEMAGE_POTION("Battlemage potion", 22458, 22455, 22452, 22449),
    COMBAT_MIX("Combat mix", 11447, 11445),
    COMBAT_POTION("Combat potion", 9745, 9743, 9741, 9739),
    COMPOST_POTION("Compost potion", 6476, 6474, 6472, 6470),
    DEFENCE_MIX("Defence mix", 11459, 11457),
    DEFENCE_POTION("Defence potion", 137, 135, 133, 2432),
    DIVINE_BASTION_POTION("Divine bastion potion", 24644, 24641, 24638, 24635),
    DIVINE_BATTLEMAGE_POTION("Divine battlemage potion", 24632, 24629, 24626, 24623),
    DIVINE_MAGIC_POTION("Divine magic potion", 23754, 23751, 23748, 23745),
    DIVINE_RANGING_POTION("Divine ranging potion", 23742, 23739, 23736, 23733),
    DIVINE_SUPER_ATTACK_POTION("Divine super attack potion", 23706, 23703, 23700, 23697),
    DIVINE_SUPER_COMBAT_POTION("Divine super combat potion", 23694, 23691, 23688, 23685),
    DIVINE_SUPER_DEFENCE_POTION("Divine super defence potion", 23730, 23727, 23724, 23721),
    DIVINE_SUPER_STRENGTH_POTION("Divine super strength potion", 23718, 23715, 23712, 23709),
    ENERGY_MIX("Energy mix", 11455, 11453),
    ENERGY_POTION("Energy potion", 3014, 3012, 3010, 3008),
    EXTENDED_ANTIFIRE("Extended antifire", 11957, 11955, 11953, 11951),
    EXTENDED_ANTIFIRE_MIX("Extended antifire mix", 11962, 11960),
    EXTENDED_SUPER_ANTIFIRE("Extended super antifire", 22218, 22215, 22212, 22209),
    EXTENDED_SUPER_ANTIFIRE_MIX("Extended super antifire mix", 22224, 22221),
    FISHING_MIX("Fishing mix", 11479, 11477),
    FISHING_POTION("Fishing potion", 155, 153, 151, 2438),
    FORGOTTEN_BREW("Forgotten brew", 27638, 27635, 27632, 27629),
    GOADING_POTION("Goading potion", 30146, 30143, 30140, 30137),
    GUTHIX_BALANCE("Guthix balance", 7666, 7664, 7662, 7660),
    HUNTER_POTION("Hunter potion", 10004, 10002, 10000, 9998),
    HUNTING_MIX("Hunting mix", 11519, 11517),
    MAGIC_ESSENCE("Magic essence", 9024, 9023, 9022, 9021),
    MAGIC_ESSENCE_MIX("Magic essence mix", 11491, 11489),
    MAGIC_MIX("Magic mix", 11515, 11513),
    MAGIC_POTION("Magic potion", 3046, 3044, 3042, 3040),
    MENAPHITE_REMEDY("Menaphite remedy", 27211, 27208, 27205, 27202),
    PRAYER_MIX("Prayer mix", 11467, 11465),
    PRAYER_POTION("Prayer potion", 143, 141, 139, 2434),
    PRAYER_REGENERATION_POTION("Prayer regeneration potion", 30134, 30131, 30128, 30125),
    RANGING_MIX("Ranging mix", 11511, 11509),
    RANGING_POTION("Ranging potion", 173, 171, 169, 2444),
    RELICYMS_BALM("Relicym's balm", 4848, 4846, 4844, 4842),
    RELICYMS_MIX("Relicym's mix", 11439, 11437),
    RESTORE_MIX("Restore mix", 11451, 11449),
    RESTORE_POTION("Restore potion", 131, 129, 127, 2430),
    SANFEW_SERUM("Sanfew serum", 10931, 10929, 10927, 10925),
    SARADOMIN_BREW("Saradomin brew", 6691, 6689, 6687, 6685),
    SERUM_207("Serum 207 ", 3414, 3412, 3410, 3408),
    STAMINA_MIX("Stamina mix", 12635, 12633),
    STAMINA_POTION("Stamina potion", 12631, 12629, 12627, 12625),
    STRENGTH_MIX("Strength mix", 11441, 11443),
    STRENGTH_POTION("Strength potion", 119, 117, 115, 113),
    SUPER_ANTIFIRE_MIX("Super antifire mix", 21997, 21994),
    SUPER_ANTIFIRE_POTION("Super antifire potion", 21987, 21984, 21981, 21978),
    SUPER_ATTACK("Super attack", 149, 147, 145, 2436),
    SUPER_COMBAT_POTION("Super combat potion", 12701, 12699, 12697, 12695),
    SUPER_DEF_MIX("Super def. mix", 11499, 11497),
    SUPER_DEFENCE("Super defence", 167, 165, 163, 2442),
    SUPER_ENERGY("Super energy", 3022, 3020, 3018, 3016),
    SUPER_ENERGY_MIX("Super energy mix", 11483, 11481),
    SUPER_RESTORE("Super restore", 3030, 3028, 3026, 3024),
    SUPER_RESTORE_MIX("Super restore mix", 11495, 11493),
    SUPER_STR_MIX("Super str. mix", 11487, 11485),
    SUPER_STRENGTH("Super strength", 161, 159, 157, 2440),
    SUPERANTIPOISON("Superantipoison", 185, 183, 181, 2448),
    SUPERATTACK_MIX("Superattack mix", 11471, 11469),
    WEAPON_POISON("Weapon poison", 187),
    WEAPON_POISON_P("Weapon poison(+)", 5937),
    WEAPON_POISON_PP("Weapon poison(++)", 5940),
    ZAMORAK_BREW("Zamorak brew", 193, 191, 189, 2450),
    ZAMORAK_MIX("Zamorak mix", 11523, 11521),
    ;
    @Nonnull
    private final String baseName;
    @Nonnull
    private final List<Integer> itemIDs;

    Potion(@Nonnull String name, Integer... itemIDs) {
        this.baseName = name;
        this.itemIDs = Arrays.asList(itemIDs);
    }

    public int getItemID(int doses) {
        int index = doses - 1;
        if (index < 0 || index >= getItemIDs().size()) {
            return -1;
        }
        return getItemIDs().get(index);
    }

    @Nullable
    public String getName(int doses) {
        if (itemIDs.size() <= 1) {
            return getBaseName();
        }
        if (doses < 1 || doses > getItemIDs().size()) {
            return null;
        }
        return String.format("%s(%d)", getBaseName(), doses);
    }
}
