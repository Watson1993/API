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
     * Gets the Quest.Status representing the of the quest.
     * @return the status of the quest, {@link Quest.Status#UNKNOWN} if reading the status failed
     * @see Quest.Status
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
        UNKNOWN;

        public static Status of(int id) {
            switch (id) {
                case 2:
                    return COMPLETE;
                case 1:
                    return NOT_STARTED;
                case -1:
                    return UNKNOWN;
                default:
                    return IN_PROGRESS;
            }
        }
    }

    enum OSRS implements Quest {
        /* Free Quests */
        COOKS_ASSISTANT(17, "Cook's Assistant"),
        DEMON_SLAYER(25, "Demon Slayer"),
        THE_RESTLESS_GHOST(120, "The Restless Ghost"),
        ROMEO_AND_JULIET(121, "Romeo & Juliet"),
        SHEEP_SHEARER(131, "Sheep Shearer"),
        SHIELD_OF_ARRAV(132, "Shield of Arrav"),
        ERNEST_THE_CHICKEN(44, "Ernest the Chicken"),
        VAMPYRE_SLAYER(155, "Vampyre Slayer"),
        IMP_CATCHER(76, "Imp Catcher"),
        PRINCE_ALI_RESCUE(112, "Prince Ali Rescue"),
        DORICS_QUEST(30, "Doric's Quest"),
        BLACK_KNIGHTS_FORTRESS(10, "Black Knights' Fortress"),
        WITCHS_POTION(161, "Witch's Potion"),
        THE_KNIGHTS_SWORD(83, "The Knight's Sword"),
        GOBLIN_DIPLOMACY(64, "Goblin Diplomacy"),
        PIRATES_TREASURE(108, "Pirate's Treasure"),
        DRAGON_SLAYER_I(31, "Dragon Slayer I"),
        RUNE_MYSTERIES(125, "Rune Mysteries"),
        MISTHALIN_MYSTERY(94, "Misthalin Mystery"),
        THE_CORSAIR_CURSE(18, "The Corsair Curse"),
        X_MARKS_THE_SPOT(162, "X Marks the Spot"),
        /* Members Quests */
        BELOW_ICE_MOUNTAIN(6, "Below Ice Mountain"),
        DRUIDIC_RITUAL(34, "Druidic Ritual"),
        LOST_CITY(86, "Lost City"),
        WITCHS_HOUSE(160, "Witch's House"),
        MERLINS_CRYSTAL(93, "Merlin's Crystal"),
        HEROES_QUEST(72, "Heroes' Quest"),
        SCORPION_CATCHER(126, "Scorpion Catcher"),
        FAMILY_CREST(48, "Family Crest"),
        TRIBAL_TOTEM(151, "Tribal Totem"),
        FISHING_CONTEST(52, "Fishing Contest"),
        MONKS_FRIEND(97, "Monk's Friend"),
        CLOCK_TOWER(14, "Clock Tower"),
        TEMPLE_OF_IKOV(146, "Temple of Ikov"),
        HOLY_GRAIL(73, "Holy Grail"),
        TREE_GNOME_VILLAGE(150, "Tree Gnome Village"),
        FIGHT_ARENA(51, "Fight Arena"),
        HAZEEL_CULT(71, "Hazeel Cult"),
        SHEEP_HERDER(130, "Sheep Herder"),
        PLAGUE_CITY(109, "Plague City"),
        SEA_SLUG(127, "Sea Slug"),
        WATERFALL_QUEST(158, "Waterfall Quest"),
        BIOHAZARD(9, "Biohazard"),
        JUNGLE_POTION(80, "Jungle Potion"),
        THE_GRAND_TREE(66, "The Grand Tree"),
        SHILO_VILLAGE(133, "Shilo Village"),
        UNDERGROUND_PASS(154, "Underground Pass"),
        OBSERVATORY_QUEST(105, "Observatory Quest"),
        THE_TOURIST_TRAP(148, "The Tourist Trap"),
        WATCHTOWER(157, "Watchtower"),
        DWARF_CANNON(35, "Dwarf Cannon"),
        MURDER_MYSTERY(101, "Murder Mystery"),
        THE_DIG_SITE(29, "The Dig Site"),
        GERTRUDES_CAT(60, "Gertrude's Cat"),
        LEGENDS_QUEST(85, "Legends' Quest"),
        BIG_CHOMPY_BIRD_HUNTING(8, "Big Chompy Bird Hunting"),
        ELEMENTAL_WORKSHOP_I(38, "Elemental Workshop I"),
        PRIEST_IN_PERIL(111, "Priest in Peril"),
        NATURE_SPIRIT(103, "Nature Spirit"),
        DEATH_PLATEAU(23, "Death Plateau"),
        TROLL_STRONGHOLD(153, "Troll Stronghold"),
        TAI_BWO_WANNAI_TRIO(141, "Tai Bwo Wannai Trio"),
        REGICIDE(119, "Regicide"),
        EADGARS_RUSE(36, "Eadgar's Ruse"),
        SHADES_OF_MORTTON(128, "Shades of Mort'ton"),
        THE_FREMENNIK_TRIALS(57, "The Fremennik Trials"),
        HORROR_FROM_THE_DEEP(74, "Horror from the Deep"),
        THRONE_OF_MISCELLANIA(147, "Throne of Miscellania"),
        MONKEY_MADNESS_I(95, "Monkey Madness I"),
        HAUNTED_MINE(70, "Haunted Mine"),
        TROLL_ROMANCE(152, "Troll Romance"),
        IN_SEARCH_OF_THE_MYREQUE(79, "In Search of the Myreque"),
        CREATURE_OF_FENKENSTRAIN(19, "Creature of Fenkenstrain"),
        ROVING_ELVES(122, "Roving Elves"),
        GHOSTS_AHOY(62, "Ghosts Ahoy"),
        ONE_SMALL_FAVOUR(107, "One Small Favour"),
        MOUNTAIN_DAUGHTER(98, "Mountain Daughter"),
        BETWEEN_A_ROCK(7, "Between a Rock..."),
        THE_FEUD(50, "The Feud"),
        THE_GOLEM(65, "The Golem"),
        DESERT_TREASURE(27, "Desert Treasure"),
        ICTHLARINS_LITTLE_HELPER(75, "Icthlarin's Little Helper"),
        TEARS_OF_GUTHIX(145, "Tears of Guthix"),
        ZOGRE_FLESH_EATERS(163, "Zogre Flesh Eaters"),
        THE_LOST_TRIBE(87, "The Lost Tribe"),
        THE_GIANT_DWARF(63, "The Giant Dwarf"),
        RECRUITMENT_DRIVE(118, "Recruitment Drive"),
        MOURNINGS_END_PART_I(99, "Mourning's End Part I"),
        FORGETTABLE_TALE(53, "Forgettable Tale..."),
        GARDEN_OF_TRANQUILLITY(58, "Garden of Tranquillity"),
        A_TAIL_OF_TWO_CATS(142, "A Tail of Two Cats"),
        WANTED(156, "Wanted!"),
        MOURNINGS_END_PART_II(100, "Mourning's End Part II"),
        RUM_DEAL(124, "Rum Deal"),
        SHADOW_OF_THE_STORM(129, "Shadow of the Storm"),
        MAKING_HISTORY(92, "Making History"),
        RATCATCHERS(116, "Ratcatchers"),
        SPIRITS_OF_THE_ELID(139, "Spirits of the Elid"),
        DEVIOUS_MINDS(28, "Devious Minds"),
        THE_HAND_IN_THE_SAND(69, "The Hand in the Sand"),
        ENAKHRAS_LAMENT(40, "Enakhra's Lament"),
        CABIN_FEVER(12, "Cabin Fever"),
        FAIRYTALE_I_GROWING_PAINS(46, "Fairytale I - Growing Pains"),
        RECIPE_FOR_DISASTER(117, "Recipe for Disaster"),
        IN_AID_OF_THE_MYREQUE(77, "In Aid of the Myreque"),
        A_SOULS_BANE(138, "A Soul's Bane"),
        RAG_AND_BONE_MAN_I(114, "Rag and Bone Man I"),
        RAG_AND_BONE_MAN_II(115, "Rag and Bone Man II"),
        SWAN_SONG(140, "Swan Song"),
        ROYAL_TROUBLE(123, "Royal Trouble"),
        DEATH_TO_THE_DORGESHUUN(24, "Death to the Dorgeshuun"),
        FAIRYTALE_II_CURE_A_QUEEN(47, "Fairytale II - Cure a Queen"),
        LUNAR_DIPLOMACY(88, "Lunar Diplomacy"),
        THE_EYES_OF_GLOUPHRIE(45, "The Eyes of Glouphrie"),
        DARKNESS_OF_HALLOWVALE(22, "Darkness of Hallowvale"),
        THE_SLUG_MENACE(136, "The Slug Menace"),
        ELEMENTAL_WORKSHOP_II(39, "Elemental Workshop II"),
        MY_ARMS_BIG_ADVENTURE(102, "My Arm's Big Adventure"),
        ENLIGHTENED_JOURNEY(42, "Enlightened Journey"),
        EAGLES_PEAK(37, "Eagles' Peak"),
        ANIMAL_MAGNETISM(0, "Animal Magnetism"),
        CONTACT(16, "Contact!"),
        COLD_WAR(15, "Cold War"),
        THE_FREMENNIK_ISLES(56, "The Fremennik Isles"),
        TOWER_OF_LIFE(149, "Tower of Life"),
        THE_GREAT_BRAIN_ROBBERY(67, "The Great Brain Robbery"),
        WHAT_LIES_BELOW(159, "What Lies Below"),
        OLAFS_QUEST(106, "Olaf's Quest"),
        ANOTHER_SLICE_OF_HAM(1, "Another Slice of H.A.M."),
        DREAM_MENTOR(33, "Dream Mentor"),
        GRIM_TALES(68, "Grim Tales"),
        KINGS_RANSOM(82, "King's Ransom"),
        MONKEY_MADNESS_II(96, "Monkey Madness II"),
        CLIENT_OF_KOUREND(13, "Client of Kourend"),
        BONE_VOYAGE(11, "Bone Voyage"),
        THE_QUEEN_OF_THIEVES(113, "The Queen of Thieves"),
        THE_DEPTHS_OF_DESPAIR(26, "The Depths of Despair"),
        DRAGON_SLAYER_II(32, "Dragon Slayer II"),
        TALE_OF_THE_RIGHTEOUS(143, "Tale of the Righteous"),
        A_TASTE_OF_HOPE(144, "A Taste of Hope"),
        MAKING_FRIENDS_WITH_MY_ARM(91, "Making Friends with My Arm"),
        THE_ASCENT_OF_ARCEUUS(3, "The Ascent of Arceuus"),
        THE_FORSAKEN_TOWER(54, "The Forsaken Tower"),
        SONG_OF_THE_ELVES(137, "Song of the Elves"),
        THE_FREMENNIK_EXILES(55, "The Fremennik Exiles"),
        SINS_OF_THE_FATHER(134, "Sins of the Father"),
        A_PORCINE_OF_INTEREST(110, "A Porcine of Interest"),
        GETTING_AHEAD(61, "Getting Ahead"),
        A_NIGHT_AT_THE_THEATRE(104, "A Night at the Theatre"),
        A_KINGDOM_DIVIDED(81, "A Kingdom Divided"),
        LAND_OF_THE_GOBLINS(165, "Land of the Goblins"),
        TEMPLE_OF_THE_EYE(167, "Temple of the Eye"),
        BENEATH_CURSED_SANDS(168, "Beneath Cursed Sands"),
        SLEEPING_GIANTS(169, "Sleeping Giants"),
        /* Subquests */
        RFD_ANOTHER_COOKS_QUEST(170, "Recipe for Disaster - Another Cook's Quest"),
        RFD_MOUNTAIN_DWARF(171, "Recipe for Disaster - Mountain Dwarf"),
        RFD_WARTFACE_AND_BENTNOZE(172, "Recipe for Disaster - Wartface & Bentnoze"),
        RFD_PIRATE_PETE(173, "Recipe for Disaster - Pirate Pete"),
        RFD_LUMBRIDGE_GUIDE(174, "Recipe for Disaster - Lumbridge Guide"),
        RFD_EVIL_DAVE(175, "Recipe for Disaster - Evil Dave"),
        RFD_SKRACH_UGLOGWEE(176, "Recipe for Disaster - Skrach Uglogwee"),
        RFD_SIR_AMIK_VARZE(177, "Recipe for Disaster - Sir Amik Varze"),
        RFD_KING_AWOWOGEI(178, "Recipe for Disaster - King Awowogei"),
        RFD_CULINAROMANCER(179, "Recipe for Disaster - Culinaromancer"),
        /* Miniquests */
        ALFRED_GRIMHANDS_BARCRAWL(4, "Alfred Grimhand's Barcrawl"),
        MAGE_ARENA_I(89, "Mage Arena I"),
        ENTER_THE_ABYSS(43, "Enter the Abyss"),
        CURSE_OF_THE_EMPTY_LORD(20, "Curse of the Empty Lord"),
        SKIPPY_AND_THE_MOGRES(135, "Skippy and the Mogres"),
        THE_ENCHANTED_KEY(41, "The Enchanted Key"),
        LAIR_OF_TARN_RAZORLOR(84, "Lair of Tarn Razorlor"),
        THE_GENERALS_SHADOW(59, "The General's Shadow"),
        ARCHITECTURAL_ALLIANCE(2, "Architectural Alliance"),
        BEAR_YOUR_SOUL(5, "Bear Your Soul"),
        FAMILY_PEST(49, "Family Pest"),
        MAGE_ARENA_II(90, "Mage Arena II"),
        IN_SEARCH_OF_KNOWLEDGE(78, "In Search of Knowledge"),
        DADDYS_HOME(21, "Daddy's Home"),
        THE_FROZEN_DOOR(164, "The Frozen Door"),
        HOPESPEARS_WILL(166, "Hopespear's Will"),
        ;

        private final static int SCRIPT_ID = 4029;
        private final int rowId;
        private final String name;

        OSRS(final int rowId, final String name) {
            this.rowId = rowId;
            this.name = name;
        }

        public int getRowId() {
            return rowId;
        }

        @Override
        public int getId() {
            var def = getDefinition();
            return def != null ? def.getId() : -1;
        }

        @Override
        public QuestDefinition getDefinition() {
            return QuestDefinitions.loadRow(getRowId());
        }

        @Override
        public String getName() {
            return getDefinition().getDisplayName();
        }

        @Nonnull
        @Override
        public Status getStatus() {
            final Integer state = CS2ScriptExecutor.getQuestStatus(rowId);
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
