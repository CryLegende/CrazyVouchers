package com.badbones69.crazyvouchers;

import com.badbones69.crazyvouchers.api.CrazyManager;
import com.badbones69.crazyvouchers.api.InventoryManager;
import com.badbones69.crazyvouchers.api.builders.types.VoucherMenu;
import com.badbones69.crazyvouchers.api.enums.FileSystem;
import com.badbones69.crazyvouchers.commands.features.CommandHandler;
import com.badbones69.crazyvouchers.config.ConfigManager;
import com.badbones69.crazyvouchers.listeners.FireworkDamageListener;
import com.badbones69.crazyvouchers.listeners.VoucherClickListener;
import com.badbones69.crazyvouchers.listeners.VoucherCraftListener;
import com.badbones69.crazyvouchers.listeners.VoucherMiscListener;
import com.badbones69.crazyvouchers.network.SharedCodes;
import com.badbones69.crazyvouchers.support.MetricsWrapper;
import com.badbones69.crazyvouchers.utils.LegacyVouchers;
import com.ryderbelserion.fusion.core.api.enums.Level;
import com.ryderbelserion.fusion.files.enums.FileType;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.files.PaperFileManager;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.badbones69.crazyvouchers.config.types.ConfigKeys;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public class CrazyVouchers extends JavaPlugin {

    public @NotNull static CrazyVouchers get() {
        return JavaPlugin.getPlugin(CrazyVouchers.class);
    }

    private final long startTime;

    public CrazyVouchers() {
        this.startTime = System.nanoTime();
    }

    private InventoryManager inventoryManager;

    private CrazyManager crazyManager;

    private SharedCodes sharedCodes;

    private LegacyVouchers legacyVouchers;

    private FusionPaper fusion;
    private PaperFileManager fileManager;

    @Override
    public void onEnable() {
        this.fusion = new FusionPaper(this);
        this.fusion.init();

        this.fileManager = this.fusion.getFileManager();

        final Path path = getDataPath();

        ConfigManager.load(getDataFolder());

        final FileSystem system = ConfigManager.getConfig().getProperty(ConfigKeys.file_system);

        this.fileManager.addPaperFile(path.resolve("users.yml"))
                .addPaperFile(path.resolve("data.yml"))
                .addFile(path.resolve("version.json"), FileType.JSON);

        switch (system) {
            case SINGLE -> this.fileManager.addPaperFile(path.resolve("codes.yml"))
                .addPaperFile(path.resolve("vouchers.yml"));
            case MULTIPLE -> this.fileManager.addPaperFolder(path.resolve("codes"))
                    .addPaperFolder(path.resolve("vouchers"));
        }

        new MetricsWrapper(4536).start();

        this.crazyManager = new CrazyManager();
        this.crazyManager.load();

        // Anciens bons en main : remplacés par le bon actuel, ils s'empilent avec les nouveaux
        this.legacyVouchers = new LegacyVouchers(this);
        this.legacyVouchers.refresh(this.crazyManager.getVouchers());

        this.sharedCodes = SharedCodes.create(this);

        this.inventoryManager = new InventoryManager();

        Methods.janitor();

        PluginManager pluginManager = getServer().getPluginManager();

        new CommandHandler();

        List.of(
                new FireworkDamageListener(),
                new VoucherClickListener(),
                new VoucherCraftListener(),
                new VoucherMiscListener(),
                new VoucherMenu()
        ).forEach(event -> pluginManager.registerEvents(event, this));

        this.fusion.log(Level.INFO, "Done (%s)", String.format(Locale.ROOT, "%.3fs", (double) (System.nanoTime() - this.startTime) / 1.0E9D));
    }

    @Override
    public void onDisable() {
        if (this.legacyVouchers != null) {
            this.legacyVouchers.stop();
        }

        if (this.sharedCodes != null) {
            this.sharedCodes.close();
        }
    }

    public @Nullable final LegacyVouchers getLegacyVouchers() {
        return this.legacyVouchers;
    }

    public @Nullable final SharedCodes getSharedCodes() {
        return this.sharedCodes;
    }

    public @NotNull final InventoryManager getInventoryManager() {
        return this.inventoryManager;
    }

    public @NotNull final CrazyManager getCrazyManager() {
        return this.crazyManager;
    }

    public @NotNull final PaperFileManager getFileManager() {
        return this.fileManager;
    }

    public @NotNull final FusionPaper getFusion() {
        return this.fusion;
    }
}