package com.badbones69.crazyvouchers.utils;

import com.badbones69.crazyvouchers.CrazyVouchers;
import com.badbones69.crazyvouchers.api.enums.misc.PersistentKeys;
import com.badbones69.crazyvouchers.api.objects.Voucher;
import de.tr7zw.changeme.nbtapi.NBT;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;

/**
 * Remplace les anciens bons que les joueurs ont encore en main par le bon actuel du même nom, pour que tous les bons d'un
 * même nom s'empilent. Le travail de parcours (connexion, coffres, ramassage, tour de 30 s) est fait par {@link ConversionObjets}.
 * <p>
 * Un bon est ancien quand il porte au moins une de ces marques :
 * <ul>
 *     <li>la clé {@code voucher} (ou {@code argument}) à la racine des données de l'objet, laissée par l'ancienne API NBT
 *     et gardée par /crazyvouchers migrate (le bon porte alors aussi la marque actuelle, mais pas le même objet) ;</li>
 *     <li>la clé {@code voucher_item_admin}, posée seulement sur les bons montrés dans le menu /crazyvouchers : elle sert
 *     à reconnaître le clic dans ce menu et ne fait rien dans la main d'un joueur, mais deux bons qui ne diffèrent que par
 *     elle ne s'empilent pas.</li>
 * </ul>
 * Le nouvel objet est construit par le code qui donne un bon ({@link Voucher#buildItem(Player, String, int)}). Seules les
 * données propres au bon sont gardées : l'argument et l'identifiant de la protection anti-duplication. Un bon dont le nom
 * n'est pas dans la configuration, ou qui porte l'avertissement de duplication, reste tel quel.
 */
public final class LegacyVouchers {

    private final CrazyVouchers plugin;

    // Bons de la configuration par nom en minuscules : une copie, la liste du gestionnaire change au rechargement
    private volatile Map<String, Voucher> vouchers = Map.of();

    private ConversionObjets conversion;
    private boolean nbtWarned;

    public LegacyVouchers(@NotNull final CrazyVouchers plugin) {
        this.plugin = plugin;
    }

    /** Au démarrage et à chaque rechargement des bons : nouvelle liste, donc nouvelles matières à surveiller. */
    public void refresh(@NotNull final Collection<Voucher> list) {
        stop();

        final Map<String, Voucher> byName = new HashMap<>();
        final Set<Material> materials = EnumSet.noneOf(Material.class);

        for (final Voucher voucher : list) {
            byName.put(voucher.getStrippedName().toLowerCase(Locale.ROOT), voucher);

            final Material material = voucher.getMaterial();

            if (material != null && !material.isAir()) materials.add(material);
        }

        this.vouchers = Map.copyOf(byName);

        if (materials.isEmpty()) return;

        try {
            this.conversion = new ConversionObjets(this.plugin, materials, this::convert);
        } catch (final RuntimeException exception) {
            // pas de planificateur Bukkit (Folia) : les anciens bons restent comme ils sont
            this.plugin.getLogger().log(Level.WARNING, "Conversion des anciens bons impossible : " + exception, exception);
        }
    }

    /** À appeler dans onDisable et avant chaque nouvelle liste. */
    public void stop() {
        if (this.conversion == null) return;

        this.conversion.arreter();

        this.conversion = null;
    }

    /** Le bon actuel pour un ancien bon, null pour tout le reste (bon déjà actuel, objet d'un autre plugin, bon inconnu). */
    private @Nullable ItemStack convert(@NotNull final ItemStack item, @NotNull final Player carrier) {
        if (!item.hasItemMeta()) return null;

        final String[] legacy = readLegacyTags(item);

        final PersistentDataContainerView container = item.getPersistentDataContainer();

        final boolean fromMenu = container.has(PersistentKeys.voucher_item_admin.getNamespacedKey());

        // rien d'ancien sur cet objet : bon déjà au format actuel ou objet quelconque
        if (legacy[0] == null && legacy[1] == null && !fromMenu) return null;

        String name = container.get(PersistentKeys.voucher_item.getNamespacedKey(), PersistentDataType.STRING);

        if (name == null || name.isEmpty()) name = legacy[0];

        if (name == null || name.isEmpty()) return null;

        final Voucher voucher = this.vouchers.get(name.toLowerCase(Locale.ROOT));

        if (voucher == null) return null;

        if (container.has(PersistentKeys.dupe_protection_warning.getNamespacedKey())) return null;

        String argument = container.get(PersistentKeys.voucher_arg.getNamespacedKey(), PersistentDataType.STRING);

        if (argument == null) argument = legacy[1];

        if (argument == null || !voucher.hasArgument()) argument = "";

        final NamespacedKey dupeKey = PersistentKeys.dupe_protection.getNamespacedKey();

        final String dupe = container.get(dupeKey, PersistentDataType.STRING);

        final ItemStack current = voucher.buildItem(carrier, argument, 1);

        // l'identifiant de l'objet en main est gardé tel quel, et jamais un nouveau donné à un bon qui n'en avait pas
        current.editPersistentDataContainer(data -> {
            if (dupe != null) {
                data.set(dupeKey, PersistentDataType.STRING, dupe);
            } else {
                data.remove(dupeKey);
            }
        });

        return current;
    }

    /** Les clés {@code voucher} et {@code argument} de l'ancienne marque, null quand elles manquent. */
    private String[] readLegacyTags(@NotNull final ItemStack item) {
        try {
            return NBT.get(item, nbt -> new String[] {
                    nbt.hasTag("voucher") ? nbt.getString("voucher") : null,
                    nbt.hasTag("argument") ? nbt.getString("argument") : null
            });
        } catch (final RuntimeException exception) {
            if (!this.nbtWarned) {
                this.nbtWarned = true;

                this.plugin.getLogger().log(Level.WARNING, "Lecture de l'ancienne marque des bons impossible : " + exception, exception);
            }

            return new String[2];
        }
    }
}
