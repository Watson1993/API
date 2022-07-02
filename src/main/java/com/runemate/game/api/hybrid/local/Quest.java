package com.runemate.game.api.hybrid.local;

import com.runemate.client.game.open.*;
import com.runemate.game.api.hybrid.entities.attributes.*;
import com.runemate.game.api.script.annotations.*;
import com.runemate.game.api.script.exceptions.*;
import java.util.*;
import javax.annotation.*;

public interface Quest {

    int getId();

    default QuestDefinition getDefinition() {
        return QuestDefinitions.load(getId());
    }

    /**
     * Gets the name of the quest
     */
    String getName();

    /**
     * Gets the status of the quest.
     */
    @Nonnull
    Status getStatus();

    /**
     * @deprecated Use {@code getDefinition().isMembers()}
     */
    @Deprecated
    boolean isMembersOnly();

    /**
     * @deprecated Use {@code getDefinition().getRewardPoints()}
     */
    @RS3Only
    @Deprecated
    int getQuestPointsRewarded();

    @RS3Only
    @Deprecated
    List<Attribute> getAttributes();

    @RS3Only
    @Deprecated
    List<Quest> getPrerequisiteQuests();

    enum Status {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETE,
        /**
         * Quest state is now more accurately resolved so this state is obsolete
         */
        @Deprecated
        UNKNOWN;

        public static Status of(int id) {
            switch (id) {
                case 2:
                    return COMPLETE;
                case 1:
                    return NOT_STARTED;
                default:
                    return IN_PROGRESS;
            }
        }
    }

    enum OSRS implements Quest {
        /* Free Quests */
        COOKS_ASSISTANT(1, "Cook's Assistant"),
        DEMON_SLAYER(2, "Demon Slayer"),
        THE_RESTLESS_GHOST(3, "The Restless Ghost"),
        ROMEO_AND_JULIET(4, "Romeo & Juliet"),
        SHEEP_SHEARER(5, "Sheep Shearer"),
        SHIELD_OF_ARRAV(6, "Shield of Arrav"),
        ERNEST_THE_CHICKEN(7, "Ernest the Chicken"),
        VAMPYRE_SLAYER(8, "Vampyre Slayer"),
        IMP_CATCHER(9, "Imp Catcher"),
        PRINCE_ALI_RESCUE(10, "Prince Ali Rescue"),
        DORICS_QUEST(11, "Doric's Quest"),
        BLACK_KNIGHTS_FORTRESS(12, "Black Knights' Fortress"),
        WITCHS_POTION(13, "Witch's Potion"),
        THE_KNIGHTS_SWORD(14, "The Knight's Sword"),
        GOBLIN_DIPLOMACY(15, "Goblin Diplomacy"),
        PIRATES_TREASURE(16, "Pirate's Treasure"),
        DRAGON_SLAYER_I(17, "Dragon Slayer I"),
        RUNE_MYSTERIES(53, "Rune Mysteries"),
        MISTHALIN_MYSTERY(141, "Misthalin Mystery"),
        THE_CORSAIR_CURSE(147, "The Corsair Curse"),
        X_MARKS_THE_SPOT(154, "X Marks the Spot"),

        /* Members Quests */
        BELOW_ICE_MOUNTAIN(162, "Below Ice Mountain"),
        DRUIDIC_RITUAL(18, "Druidic Ritual"),
        LOST_CITY(19, "Lost City"),
        WITCHS_HOUSE(20, "Witch's House"),
        MERLINS_CRYSTAL(21, "Merlin's Crystal"),
        HEROES_QUEST(22, "Heroes' Quest"),
        SCORPION_CATCHER(24, "Scorpion Catcher"),
        FAMILY_CREST(25, "Family Crest"),
        TRIBAL_TOTEM(26, "Tribal Totem"),
        FISHING_CONTEST(27, "Fishing Contest"),
        MONKS_FRIEND(28, "Monk's Friend"),
        CLOCK_TOWER(29, "Clock Tower"),
        TEMPLE_OF_IKOV(30, "Temple of Ikov"),
        HOLY_GRAIL(31, "Holy Grail"),
        TREE_GNOME_VILLAGE(32, "Tree Gnome Village"),
        FIGHT_ARENA(33, "Fight Arena"),
        HAZEEL_CULT(34, "Hazeel Cult"),
        SHEEP_HERDER(35, "Sheep Herder"),
        PLAGUE_CITY(36, "Plague City"),
        SEA_SLUG(37, "Sea Slug"),
        WATERFALL_QUEST(38, "Waterfall Quest"),
        BIOHAZARD(39, "Biohazard"),
        JUNGLE_POTION(40, "Jungle Potion"),
        THE_GRAND_TREE(41, "The Grand Tree"),
        SHILO_VILLAGE(42, "Shilo Village"),
        UNDERGROUND_PASS(43, "Underground Pass"),
        OBSERVATORY_QUEST(44, "Observatory Quest"),
        THE_TOURIST_TRAP(45, "The Tourist Trap"),
        WATCHTOWER(46, "Watchtower"),
        DWARF_CANNON(47, "Dwarf Cannon"),
        MURDER_MYSTERY(48, "Murder Mystery"),
        THE_DIG_SITE(49, "The Dig Site"),
        GERTRUDES_CAT(50, "Gertrude's Cat"),
        LEGENDS_QUEST(51, "Legends' Quest"),
        BIG_CHOMPY_BIRD_HUNTING(54, "Big Chompy Bird Hunting"),
        ELEMENTAL_WORKSHOP_I(55, "Elemental Workshop I"),
        PRIEST_IN_PERIL(56, "Priest in Peril"),
        NATURE_SPIRIT(57, "Nature Spirit"),
        DEATH_PLATEAU(58, "Death Plateau"),
        TROLL_STRONGHOLD(59, "Troll Stronghold"),
        TAI_BWO_WANNAI_TRIO(60, "Tai Bwo Wannai Trio"),
        REGICIDE(61, "Regicide"),
        EADGARS_RUSE(62, "Eadgar's Ruse"),
        SHADES_OF_MORTTON(63, "Shades of Mort'ton"),
        THE_FREMENNIK_TRIALS(64, "The Fremennik Trials"),
        HORROR_FROM_THE_DEEP(65, "Horror from the Deep"),
        THRONE_OF_MISCELLANIA(66, "Throne of Miscellania"),
        MONKEY_MADNESS_I(67, "Monkey Madness I"),
        HAUNTED_MINE(68, "Haunted Mine"),
        TROLL_ROMANCE(69, "Troll Romance"),
        IN_SEARCH_OF_THE_MYREQUE(70, "In Search of the Myreque"),
        CREATURE_OF_FENKENSTRAIN(71, "Creature of Fenkenstrain"),
        ROVING_ELVES(72, "Roving Elves"),
        GHOSTS_AHOY(73, "Ghosts Ahoy"),
        ONE_SMALL_FAVOUR(74, "One Small Favour"),
        MOUNTAIN_DAUGHTER(75, "Mountain Daughter"),
        BETWEEN_A_ROCK(76, "Between a Rock..."),
        THE_FEUD(77, "The Feud"),
        THE_GOLEM(78, "The Golem"),
        DESERT_TREASURE(79, "Desert Treasure"),
        ICTHLARINS_LITTLE_HELPER(80, "Icthlarin's Little Helper"),
        TEARS_OF_GUTHIX(81, "Tears of Guthix"),
        ZOGRE_FLESH_EATERS(82, "Zogre Flesh Eaters"),
        THE_LOST_TRIBE(83, "The Lost Tribe"),
        THE_GIANT_DWARF(84, "The Giant Dwarf"),
        RECRUITMENT_DRIVE(86, "Recruitment Drive"),
        MOURNINGS_END_PART_I(87, "Mourning's End Part I"),
        FORGETTABLE_TALE(88, "Forgettable Tale..."),
        GARDEN_OF_TRANQUILLITY(90, "Garden of Tranquillity"),
        A_TAIL_OF_TWO_CATS(91, "A Tail of Two Cats"),
        WANTED(92, "Wanted!"),
        MOURNINGS_END_PART_II(93, "Mourning's End Part II"),
        RUM_DEAL(95, "Rum Deal"),
        SHADOW_OF_THE_STORM(96, "Shadow of the Storm"),
        MAKING_HISTORY(97, "Making History"),
        RATCATCHERS(99, "Ratcatchers"),
        SPIRITS_OF_THE_ELID(100, "Spirits of the Elid"),
        DEVIOUS_MINDS(101, "Devious Minds"),
        THE_HAND_IN_THE_SAND(102, "The Hand in the Sand"),
        ENAKHRAS_LAMENT(103, "Enakhra's Lament"),
        CABIN_FEVER(104, "Cabin Fever"),
        FAIRYTALE_I_GROWING_PAINS(105, "Fairytale I - Growing Pains"),
        RECIPE_FOR_DISASTER(106, "Recipe for Disaster"),
        IN_AID_OF_THE_MYREQUE(107, "In Aid of the Myreque"),
        A_SOULS_BANE(108, "A Soul's Bane"),
        RAG_AND_BONE_MAN_I(109, "Rag and Bone Man I"),
        RAG_AND_BONE_MAN_II(110, "Rag and Bone Man II"),
        SWAN_SONG(111, "Swan Song"),
        ROYAL_TROUBLE(112, "Royal Trouble"),
        DEATH_TO_THE_DORGESHUUN(113, "Death to the Dorgeshuun"),
        FAIRYTALE_II_CURE_A_QUEEN(114, "Fairytale II - Cure a Queen"),
        LUNAR_DIPLOMACY(115, "Lunar Diplomacy"),
        THE_EYES_OF_GLOUPHRIE(116, "The Eyes of Glouphrie"),
        DARKNESS_OF_HALLOWVALE(117, "Darkness of Hallowvale"),
        THE_SLUG_MENACE(118, "The Slug Menace"),
        ELEMENTAL_WORKSHOP_II(119, "Elemental Workshop II"),
        MY_ARMS_BIG_ADVENTURE(120, "My Arm's Big Adventure"),
        ENLIGHTENED_JOURNEY(121, "Enlightened Journey"),
        EAGLES_PEAK(122, "Eagles' Peak"),
        ANIMAL_MAGNETISM(123, "Animal Magnetism"),
        CONTACT(124, "Contact!"),
        COLD_WAR(126, "Cold War"),
        THE_FREMENNIK_ISLES(127, "The Fremennik Isles"),
        TOWER_OF_LIFE(129, "Tower of Life"),
        THE_GREAT_BRAIN_ROBBERY(130, "The Great Brain Robbery"),
        WHAT_LIES_BELOW(131, "What Lies Below"),
        OLAFS_QUEST(132, "Olaf's Quest"),
        ANOTHER_SLICE_OF_HAM(133, "Another Slice of H.A.M."),
        DREAM_MENTOR(134, "Dream Mentor"),
        GRIM_TALES(135, "Grim Tales"),
        KINGS_RANSOM(136, "King's Ransom"),
        MONKEY_MADNESS_II(139, "Monkey Madness II"),
        CLIENT_OF_KOUREND(142, "Client of Kourend"),
        BONE_VOYAGE(143, "Bone Voyage"),
        THE_QUEEN_OF_THIEVES(144, "The Queen of Thieves"),
        THE_DEPTHS_OF_DESPAIR(145, "The Depths of Despair"),
        DRAGON_SLAYER_II(148, "Dragon Slayer II"),
        TALE_OF_THE_RIGHTEOUS(149, "Tale of the Righteous"),
        A_TASTE_OF_HOPE(150, "A Taste of Hope"),
        MAKING_FRIENDS_WITH_MY_ARM(151, "Making Friends with My Arm"),
        THE_ASCENT_OF_ARCEUUS(152, "The Ascent of Arceuus"),
        THE_FORSAKEN_TOWER(153, "The Forsaken Tower"),
        SONG_OF_THE_ELVES(156, "Song of the Elves"),
        THE_FREMENNIK_EXILES(157, "The Fremennik Exiles"),
        SINS_OF_THE_FATHER(158, "Sins of the Father"),
        A_PORCINE_OF_INTEREST(160, "A Porcine of Interest"),
        GETTING_AHEAD(161, "Getting Ahead"),
        A_NIGHT_AT_THE_THEATRE(163, "A Night at the Theatre"),
        A_KINGDOM_DIVIDED(164, "A Kingdom Divided"),
        LAND_OF_THE_GOBLINS(166, "Land of the Goblins"),
        TEMPLE_OF_THE_EYE(168, "Temple of the Eye"),
        BENEATH_CURSED_SANDS(169, "Beneath Cursed Sands"),
        SLEEPING_GIANTS(170, "Sleeping Giants"),
        RFD_ANOTHER_COOKS_QUEST(171, "Recipe for Disaster - Another Cook's Quest"),
        RFD_MOUNTAIN_DWARF(172, "Recipe for Disaster - Mountain Dwarf"),
        RFD_WARTFACE_AND_BENTNOZE(173, "Recipe for Disaster - Wartface & Bentnoze"),
        RFD_PIRATE_PETE(174, "Recipe for Disaster - Pirate Pete"),
        RFD_LUMBRIDGE_GUIDE(175, "Recipe for Disaster - Lumbridge Guide"),
        RFD_EVIL_DAVE(176, "Recipe for Disaster - Evil Dave"),
        RFD_SKRACH_UGLOGWEE(177, "Recipe for Disaster - Skrach Uglogwee"),
        RFD_SIR_AMIK_VARZE(178, "Recipe for Disaster - Sir Amik Varze"),
        RFD_KING_AWOWOGEI(179, "Recipe for Disaster - King Awowogei"),
        RFD_CULINAROMANCER(180, "Recipe for Disaster - Culinaromancer"),

        /* Miniquests */
        ALFRED_GRIMHANDS_BARCRAWL(23, "Alfred Grimhand's Barcrawl"),
        MAGE_ARENA_I(52, "Mage Arena I"),
        ENTER_THE_ABYSS(85, "Enter the Abyss"),
        CURSE_OF_THE_EMPTY_LORD(89, "Curse of the Empty Lord"),
        SKIPPY_AND_THE_MOGRES(94, "Skippy and the Mogres"),
        THE_ENCHANTED_KEY(98, "The Enchanted Key"),
        LAIR_OF_TARN_RAZORLOR(125, "Lair of Tarn Razorlor"),
        THE_GENERALS_SHADOW(128, "The General's Shadow"),
        ARCHITECTURAL_ALLIANCE(137, "Architectural Alliance"),
        BEAR_YOUR_SOUL(138, "Bear Your Soul"),
        FAMILY_PEST(140, "Family Pest"),
        MAGE_ARENA_II(146, "Mage Arena II"),
        IN_SEARCH_OF_KNOWLEDGE(155, "In Search of Knowledge"),
        DADDYS_HOME(159, "Daddy's Home"),
        THE_FROZEN_DOOR(165, "The Frozen Door"),
        HOPESPEARS_WILL(167, "Hopespear's Will"),
        ;

        private final static int SCRIPT_ID = 4029;
        private final int id;
        private final String name;

        OSRS(final int id, final String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int getId() {
            return id;
        }

        @Override
        public String getName() {
            return name;
        }

        @Nonnull
        @Override
        public Status getStatus() {
            final Integer state = CS2ScriptExecutor.getQuestStatus(id);
            return state == null ? Status.NOT_STARTED : Status.of(state);
        }

        @Override
        public boolean isMembersOnly() {
            var def = getDefinition();
            return def != null && def.isMembers();
        }

        @Override
        @RS3Only
        public int getQuestPointsRewarded() {
            throw new RS3Exception();
        }

        @Override
        @RS3Only
        public List<Attribute> getAttributes() {
            throw new RS3Exception();
        }

        @Override
        @RS3Only
        public List<Quest> getPrerequisiteQuests() {
            throw new RS3Exception();
        }
    }
}
