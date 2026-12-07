package ru.tabhelper;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class AntiSpam {
   private static int hidden = 0;

   private AntiSpam() {
   }

   public static int hidden() {
      return hidden;
   }

   public static boolean shouldHide(String text, String senderName) {
      Config c = Config.get();
      if (c.antiSpam && text != null) {
         String lower = text.toLowerCase(Locale.ROOT);
         if (senderName != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && senderName.equalsIgnoreCase(mc.player.getName().getString())) {
               return false;
            }
         }

         if (matches(lower, c.keepPatterns)) {
            return false;
         } else if (matches(lower, c.hidePatterns)) {
            ++hidden;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean shouldSkipText(String text) {
      Config c = Config.get();
      return c.antiSpam && text != null ? matches(text.toLowerCase(Locale.ROOT), c.skipTexts) : false;
   }

   private static boolean matches(String lower, List<String> patterns) {
      if (patterns == null) {
         return false;
      } else {
         for(String pattern : patterns) {
            if (pattern != null && !pattern.isBlank()) {
               String p = pattern.toLowerCase(Locale.ROOT).trim();
               if (!p.isEmpty() && lower.contains(p)) {
                  return true;
               }
            }
         }

         return false;
      }
   }
}
