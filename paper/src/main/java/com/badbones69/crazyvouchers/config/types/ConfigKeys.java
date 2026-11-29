package com.badbones69.crazyvouchers.config.types;

import ch.jalu.configme.Comment;
import ch.jalu.configme.SettingsHolder;
import ch.jalu.configme.configurationdata.CommentsConfiguration;
import ch.jalu.configme.properties.Property;
import com.badbones69.crazyvouchers.api.enums.FileSystem;
import com.badbones69.crazyvouchers.api.enums.State;
import static ch.jalu.configme.properties.PropertyInitializer.newBeanProperty;
import static ch.jalu.configme.properties.PropertyInitializer.newProperty;

public class ConfigKeys implements SettingsHolder {
    
    protected ConfigKeys() {}

    @Override
    public void registerComments(CommentsConfiguration conf) {
        String[] header = {
                "Support: https://discord.gg/badbones-s-live-chat-182615261403283459",
                "Github: https://github.com/Crazy-Crew",
                "",
                "Issues: https://github.com/Crazy-Crew/CrazyVouchers/issues",
                "Features: https://github.com/Crazy-Crew/CrazyVouchers/issues",
                ""
        };

        String[] deprecation = {
                "",
                "Warning: This section is subject to change so it is considered deprecated.",
                "This is your warning before the change happens.",
                ""
        };
        
        conf.setComment("root", header);

        conf.setComment("settings", "Generic plugin settings.");

        conf.setComment("settings.dupe-protection", "Dupe protection settings.");

        conf.setComment("settings.dupe-protection.warning", "Dupe protection warning settings.");

        conf.setComment("settings.recipes", "Recipe settings.");

        conf.setComment("reseau", new String[]{
                "Codes partagés entre les serveurs Opale reliés par SHNetwork.",
                "Un code à usage unique ne peut être utilisé qu'une seule fois sur tout le réseau et la limite d'un code est commune.",
                "Sans SHNetwork sur le serveur, rien ne change : users.yml reste utilisé.",
                "Les vouchers (items), leur limiteur par joueur et la protection anti-duplication ne sont pas concernés."
        });

        conf.setComment("reseau.base-de-donnees", "Base partagée par tous les serveurs (tables crazyvouchers_codes et crazyvouchers_code_limits, créées au démarrage).");

        conf.setComment("settings.sounds", new String[]{
                "Sons joués au joueur seul : sound (entity.villager.no ou ENTITY_VILLAGER_NO, vide ou none : aucun son), volume, pitch.",
                "Le son d'un bon ou d'un code utilisé se règle dans son fichier (options.sound)."
        });
    }

    @Comment({
            "This option will let you test a different way of picking random numbers. If you have any issues, You can set it back to false.",
            "",
            "If the option is set to false, items should be more random in theory."
    })
    public static final Property<Boolean> use_different_random = newProperty("root.use-different-random", false);

    @Comment({
            "This will allow you to use a new items layout which should be much more straight forward, less prone to errors.",
            "You can run /crazyvouchers migrate -mt NewItemFormat which should migrate all existing prizes after you set this to true",
            "",
            "Take a backup before you run the migration as there may be bugs."
    })
    public static final Property<Boolean> use_different_items_layout = newProperty("root.use-different-items-layout", false);

    @Comment({
            "This option will tell the plugin to send all messages as action bars or messages in chat.",
            "",
            "send_message -> sends messages in chat.",
            "send_actionbar -> sends messages in actionbar.",
            ""
    })
    public static final Property<State> message_state = newBeanProperty(State.class, "root.message-state", State.send_message);

    @Comment("This will wipe the example folder on /crazyvouchers reload or plugin startup. so you always have fresh examples to look at.")
    public static final Property<Boolean> update_examples_folder = newProperty("root.update-examples-folder", true);

    @Comment("Sends anonymous statistics to https://bstats.org/plugin/bukkit/Vouchers/4536")
    public static final Property<Boolean> toggle_metrics = newProperty("root.toggle-metrics", true);
    
    @Comment("The prefix that shows up for all commands.")
    public static final Property<String> command_prefix = newProperty("settings.prefix", "<gray>[<gold>CrazyVouchers<gray>]: ");

    @Comment("""
            This option allows you to switch between the following:
            ⤷ vouchers.yml and codes.yml
             ⤷ these files handle all files!
            ⤷ vouchers and codes that act like the crates folder in CrazyCrates
             ⤷ each file is considered a voucher with the name of the file being the voucher name
            
            ⤷ Once you switch this, You should run /crazyvouchers migrate -mt VouchersSwitch otherwise you will have no vouchers.
            
            ⤷ Available types
              ⤷ SINGLE
              ⤷ MULTIPLE
            """)
    public static final Property<FileSystem> file_system = newBeanProperty(FileSystem.class, "settings.file-system", FileSystem.MULTIPLE);

    @Comment({
            "Vouchers will no longer be able to stack, as each one has a unique identifier",
            "Once the voucher is used, the uuid attached is thrown in a file.",
            "",
            "If you turn this option off, no new uuids will be attached or checked",
            "however previous vouchers will still not stack, obviously."
    })
    public static final Property<Boolean> dupe_protection = newProperty("settings.dupe-protection.enabled", false);

    @Comment("This decides whether a line should be added to duplicated voucher lore to avoid scams.")
    public static final Property<Boolean> dupe_protection_toggle_warning = newProperty("settings.dupe-protection.warning.enabled", false);

    @Comment("The line to add to the lore of an item. This message supports PlaceholderAPI")
    public static final Property<String> dupe_protection_warning = newProperty("settings.dupe-protection.warning.value", "<red>This item has been duplicated");

    @Comment("If you set this to true, you will be allowing vouchers to be used in off hand.")
    public static final Property<Boolean> allow_off_hand_usage = newProperty("settings.allow-off-hand-usage", false);

    @Comment("Pick which locale you want to use if your server is in another language.")
    public static final Property<String> locale_file = newProperty("settings.locale", "en-US");

    @Comment("Whether you should only be allowed to use vouchers in survival.")
    public static final Property<Boolean> must_be_in_survival = newProperty("settings.survival-only", true);

    @Comment({
            "If you have this set to true, The voucher cannot be used in recipes.",
            "If you have this set to false, The voucher can be used in recipes.",
    })
    public static final Property<Boolean> prevent_using_vouchers_in_recipes_toggle = newProperty("settings.recipes.toggle", true);

    @Comment({
            "If you have this set to true, The alert is sent to the player.",
            "If you have this set to false, There is no alert.",
    })
    public static final Property<Boolean> prevent_using_vouchers_in_recipes_alert = newProperty("settings.recipes.alert", false);

    @Comment("Active le partage des codes quand SHNetwork est installé sur ce serveur.")
    public static final Property<Boolean> network_enabled = newProperty("reseau.actif", true);

    @Comment("Adresse JDBC de la base partagée.")
    public static final Property<String> network_url = newProperty("reseau.base-de-donnees.url", "jdbc:mysql://127.0.0.1:3306/bo_net?useSSL=false&allowPublicKeyRetrieval=true");

    @Comment("Utilisateur de la base.")
    public static final Property<String> network_user = newProperty("reseau.base-de-donnees.utilisateur", "CHANGE_ME");

    @Comment("Mot de passe de la base.")
    public static final Property<String> network_password = newProperty("reseau.base-de-donnees.mot-de-passe", "CHANGE_ME");

    @Comment({
            "Délai maximal de connexion et de réponse de la base, en millisecondes.",
            "Une base qui ne répond pas fait refuser le code, jamais l'accorder une deuxième fois."
    })
    public static final Property<Integer> network_timeout = newProperty("reseau.base-de-donnees.delai-ms", 3000);

    @Comment("Bon ou code refusé : pas le droit, pas dans ce monde, limite atteinte, délai, main gauche, mode créatif, code inconnu ou déjà pris.")
    public static final Property<String> sound_refused = newProperty("settings.sounds.refused.sound", "entity.villager.no");

    @Comment("Volume du son d'un bon refusé.")
    public static final Property<Double> sound_refused_volume = newProperty("settings.sounds.refused.volume", 0.6);

    @Comment("Hauteur du son d'un bon refusé.")
    public static final Property<Double> sound_refused_pitch = newProperty("settings.sounds.refused.pitch", 1.0);

    @Comment("Page suivante ou précédente du menu des bons (/crazyvouchers admin).")
    public static final Property<String> sound_menu_page = newProperty("settings.sounds.menu-page.sound", "item.book.page_turn");

    @Comment("Volume du son de changement de page.")
    public static final Property<Double> sound_menu_page_volume = newProperty("settings.sounds.menu-page.volume", 0.8);

    @Comment("Hauteur du son de changement de page.")
    public static final Property<Double> sound_menu_page_pitch = newProperty("settings.sounds.menu-page.pitch", 1.0);

    @Comment("Bon pris dans le menu des bons.")
    public static final Property<String> sound_menu_give = newProperty("settings.sounds.menu-give.sound", "entity.experience_orb.pickup");

    @Comment("Volume du son d'un bon pris dans le menu.")
    public static final Property<Double> sound_menu_give_volume = newProperty("settings.sounds.menu-give.volume", 0.35);

    @Comment("Hauteur du son d'un bon pris dans le menu.")
    public static final Property<Double> sound_menu_give_pitch = newProperty("settings.sounds.menu-give.pitch", 1.2);
}
