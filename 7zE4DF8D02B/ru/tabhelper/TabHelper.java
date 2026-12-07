package ru.tabhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TabHelper implements ClientModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("TabHelper");

   public void onInitializeClient() {
      Config.load();
      ClientTickEvents.END_CLIENT_TICK.register(Watcher::tick);
      ClientReceiveMessageEvents.ALLOW_CHAT.register((ClientReceiveMessageEvents.AllowChat)(message, signedMessage, sender, params, timestamp) -> {
         String senderName = sender == null ? null : sender.name();
         return !AntiSpam.shouldHide(message.getString(), senderName);
      });
      ClientReceiveMessageEvents.ALLOW_GAME.register((ClientReceiveMessageEvents.AllowGame)(message, overlay) -> !AntiSpam.shouldHide(message.getString(), (String)null));
      LOGGER.info("TabHelper initialized. Settings: F6, start/pause: F7, chat: F8");
   }

   public static void openSettings() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui.screen() == null) {
         mc.gui.setScreen(new SettingsScreen());
      }

   }
}
