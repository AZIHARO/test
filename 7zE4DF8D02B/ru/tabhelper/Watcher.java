package ru.tabhelper;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.lwjgl.glfw.GLFW;

public final class Watcher {
   private static final Set<String> DOWN = new HashSet();
   private static long lastSend = 0L;
   private static int index = 0;
   private static int sent = 0;
   private static String shownText = "";
   private static long shownUntil = 0L;

   private Watcher() {
   }

   public static int sent() {
      return sent;
   }

   public static String shownText() {
      return shownText;
   }

   public static void toggle() {
      Config c = Config.get();
      c.running = !c.running;
      if (c.running) {
         index = 0;
         lastSend = 0L;
      }

      Config.save();
   }

   public static void tick(Minecraft mc) {
      Config c = Config.get();
      boolean canAct = mc.gui.screen() == null && mc.player != null && mc.getConnection() != null;
      handleKey(mc, c.settingsKey, canAct, TabHelper::openSettings);
      handleKey(mc, c.toggleKey, canAct, Watcher::toggle);
      handleKey(mc, c.chatKey, canAct, Watcher::openChatWithCommand);
      DOWN.clear();

      for(String key : new String[]{c.settingsKey, c.toggleKey, c.chatKey}) {
         InputConstants.Key k = key(key);
         if (k != null && isDown(mc, k)) {
            DOWN.add(key);
         }
      }

      if (c.running && canAct && !c.texts.isEmpty()) {
         long now = System.currentTimeMillis();
         if (now - lastSend >= (long)c.intervalMs) {
            lastSend = now;
            String text = (String)c.texts.get(index);
            send(mc, text);
            shownText = text;
            shownUntil = now + (long)c.intervalMs;
            ++index;
            if (index >= c.texts.size()) {
               if (c.loop) {
                  index = 0;
               } else {
                  index = c.texts.size() - 1;
                  c.running = false;
                  Config.save();
               }
            }

         }
      }
   }

   private static void send(Minecraft mc, String text) {
      if (!AntiSpam.shouldSkipText(text)) {
         ClientPacketListener connection = mc.getConnection();
         if (connection != null) {
            Config c = Config.get();
            if (c.mode.equals("suffix") || c.mode.equals("both")) {
               connection.sendCommand(withoutSlash(c.suffixCommand + text));
               ++sent;
            }

            if (c.mode.equals("prefix") || c.mode.equals("both")) {
               connection.sendCommand(withoutSlash(c.prefixCommand + text));
               ++sent;
            }

         }
      }
   }

   private static String withoutSlash(String command) {
      String s = command == null ? "" : command.trim();
      return s.startsWith("/") ? s.substring(1) : s;
   }

   public static void openChatWithCommand() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.gui.screen() == null) {
         Config c = Config.get();
         String cmd = c.mode.equals("prefix") ? c.prefixCommand : c.suffixCommand;
         mc.gui.setScreen(new ChatScreen(cmd, false));
      }
   }

   private static void handleKey(Minecraft mc, String name, boolean canAct, Runnable action) {
      if (canAct && name != null && !name.isBlank() && !Config.isUnbound(name)) {
         InputConstants.Key k = key(name);
         if (k != null && isDown(mc, k)) {
            if (!DOWN.contains(name)) {
               action.run();
            }

         }
      }
   }

   private static InputConstants.Key key(String name) {
      try {
         InputConstants.Key k = InputConstants.getKey(name);
         return k.getValue() < 0 ? null : k;
      } catch (RuntimeException var2) {
         return null;
      }
   }

   private static boolean isDown(Minecraft mc, InputConstants.Key k) {
      if (k.getType() == Type.MOUSE) {
         return GLFW.glfwGetMouseButton(mc.getWindow().handle(), k.getValue()) == 1;
      } else {
         return InputConstants.isKeyDown(mc.getWindow(), k.getValue());
      }
   }
}
