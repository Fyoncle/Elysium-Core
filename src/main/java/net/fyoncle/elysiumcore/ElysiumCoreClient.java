package net.fyoncle.elysiumcore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.loader.api.FabricLoader;
import net.fyoncle.elysiumcore.client.GingerbreadCookieVariants;
import net.fyoncle.elysiumcore.compatibility.EnchantmentInsightsTooltipState;
import net.fyoncle.elysiumcore.custommenus.MainMenuLayout;
import net.fyoncle.elysiumcore.custommenus.RamWarningMenu;
import net.fyoncle.elysiumcore.custommenus.WelcomeMenu;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.IllagerEntityModel;
import net.minecraft.item.BannerItem;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;

public class ElysiumCoreClient implements ClientModInitializer {

    public static final String MOD_ID = ElysiumCoreCommon.MOD_ID;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final float MIN_RECOMMENDED_RAM = 5.0f;

    private boolean ramWarningHandled = false;
    private boolean welcomeHandled = false;

    public static final EntityModelLayer ICEOLOGER_REDIRECT = new EntityModelLayer(
            Identifier.of("minecraft", "evoker2"), "main");

    public static boolean iceologerLayerRegistered = false;

    @Override
    public void onInitializeClient() {
        ElysiumCoreConfig.init();
        if (ElysiumCoreConfig.config.compatibility.turnFriendsAndFoesIceologerToDrodisIllagers
                && FabricLoader.getInstance().isModLoaded("friendsandfoes")) {
            EntityModelLayerRegistry.registerModelLayer(
                    ICEOLOGER_REDIRECT, IllagerEntityModel::getTexturedModelData);
            iceologerLayerRegistered = true;
        }
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> GingerbreadCookieVariants.register());
        registerStartupScreens();
        registerMainMenuLayout();
        registerEnchantmentInsightsReset();

        if (FabricLoader.getInstance().isModLoaded("field")
                && FabricLoader.getInstance().isModLoaded("mbf")) {
            ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
                if (stack.getItem() instanceof BannerItem) {
                    lines.removeIf(line -> line.getContent() instanceof TranslatableTextContent content
                            && content.getKey().equals("tooltip.mbf.max_banner_layers"));
                }
            });
        }
    }

    private void registerEnchantmentInsightsReset() {
        if (!FabricLoader.getInstance().isModLoaded("enchantmentinsights"))
            return;
        Identifier latePhase = Identifier.of(MOD_ID, "enchantment_insights_reset");
        ItemTooltipCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, latePhase);
        ItemTooltipCallback.EVENT.register(latePhase,
                (stack, context, type, lines) -> EnchantmentInsightsTooltipState.reset());
    }

    private void registerMainMenuLayout() {
        Identifier latePhase = Identifier.of(MOD_ID, "main_menu_layout");
        ScreenEvents.AFTER_INIT.addPhaseOrdering(Event.DEFAULT_PHASE, latePhase);
        ScreenEvents.AFTER_INIT.register(latePhase, (client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                MainMenuLayout.apply(screen);
            }
        });
    }

    private void registerStartupScreens() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getOverlay() != null || !(client.currentScreen instanceof TitleScreen)) {
                return;
            }

            if (!ramWarningHandled) {
                ramWarningHandled = true;
                if (shouldShowRamWarning()) {
                    client.setScreen(new RamWarningMenu(client.currentScreen));
                    return;
                }
            }

            if (!welcomeHandled) {
                welcomeHandled = true;
                if (!ElysiumCoreConfig.config.state.seenWelcomeScreen) {
                    client.setScreen(new WelcomeMenu(client.currentScreen));
                }
            }
        });
    }

    private boolean shouldShowRamWarning() {
        return !ElysiumCoreConfig.config.state.disableRamWarningScreen
                && RamWarningMenu.getAllocatedRam() < MIN_RECOMMENDED_RAM;
    }
}