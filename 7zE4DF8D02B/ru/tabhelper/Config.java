package ru.tabhelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
   private static Config instance;
   public static final String NO_KEY = "none";
   public List<String> texts = new ArrayList(List.of("Wait", "plz"));
   public int intervalMs = 250;
   public String mode = "suffix";
   public String suffixCommand = "/tab suffix set ";
   public String prefixCommand = "/tab prefix set ";
   public boolean loop = true;
   public boolean running = false;
   public String settingsKey = "key.keyboard.f6";
   public String toggleKey = "key.keyboard.f7";
   public String chatKey = "key.keyboard.f8";
   public boolean antiSpam = true;
   public List<String> hidePatterns = new ArrayList(List.of("установлен новый префикс", "установлен новый суффикс", "тебе установлен", "вам установлен", "new prefix has been set", "new suffix has been set", "неизвестная или неполная команда", "unknown or incomplete command"));
   public List<String> keepPatterns = new ArrayList();
   public List<String> skipTexts = new ArrayList();

   public static boolean isUnbound(String name) {
      return "none".equals(name);
   }

   public static Config get() {
      if (instance == null) {
         load();
      }

      return instance;
   }

   public static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("TabHelper.json");
   }

   public static void load() {
      Config loaded = null;
      Path file = path();

      try {
         if (Files.exists(file, new LinkOption[0])) {
            loaded = (Config)GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Config.class);
         }
      } catch (RuntimeException | IOException e) {
         TabHelper.LOGGER.error("Could not read TabHelper.json, using defaults", e);
      }

      instance = loaded == null ? new Config() : loaded;
      sanitize();
      save();
   }

   public static void save() {
      if (instance != null) {
         try {
            Path file = path();
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(instance), StandardCharsets.UTF_8);
         } catch (IOException e) {
            TabHelper.LOGGER.error("Could not save TabHelper.json", e);
         }

      }
   }

   private static void sanitize() {
      Config c = instance;
      if (c.texts == null || c.texts.isEmpty()) {
         c.texts = new ArrayList(List.of("Wait", "plz"));
      }

      if (c.mode == null || !c.mode.equals("suffix") && !c.mode.equals("prefix") && !c.mode.equals("both")) {
         c.mode = "suffix";
      }

      if (c.suffixCommand == null) {
         c.suffixCommand = "/tab suffix set ";
      }

      if (c.prefixCommand == null) {
         c.prefixCommand = "/tab prefix set ";
      }

      c.settingsKey = validKey(c.settingsKey, "key.keyboard.f6");
      c.toggleKey = validKey(c.toggleKey, "key.keyboard.f7");
      c.chatKey = validKey(c.chatKey, "key.keyboard.f8");
      c.intervalMs = c.intervalMs < 50 ? 50 : Math.min(c.intervalMs, 60000);
      if (c.hidePatterns == null) {
         c.hidePatterns = new ArrayList();
      }

      if (c.keepPatterns == null) {
         c.keepPatterns = new ArrayList();
      }

      if (c.skipTexts == null) {
         c.skipTexts = new ArrayList();
      }

      String noise = "неизвестная или неполная команда";
      boolean hasNoise = false;

      for(String p : c.hidePatterns) {
         if (p != null && p.toLowerCase(Locale.ROOT).contains(noise)) {
            hasNoise = true;
         }
      }

      if (!hasNoise) {
         c.hidePatterns.add(noise);
      }

   }

   private static String validKey(String value, String fallback) {
      return value != null && !value.isBlank() ? value : fallback;
   }

   public static String join(List<String> list) {
      return list == null ? "" : String.join(",", list);
   }

   public static List<String> split(String raw) {
      List<String> list = new ArrayList();
      if (raw != null) {
         for(String part : raw.split("[,;]", -1)) {
            String s = part.trim();
            if (!s.isEmpty()) {
               list.add(s);
            }
         }
      }

      return list;
   }

   public static String joinTexts() {
      return String.join(",", get().texts);
   }

   public static void setTexts(String raw) {
      List<String> list = split(raw);
      get().texts = (List<String>)(list.isEmpty() ? new ArrayList(List.of("Wait", "plz")) : list);
   }
}
