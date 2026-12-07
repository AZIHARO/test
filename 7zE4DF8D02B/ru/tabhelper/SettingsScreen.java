package ru.tabhelper;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
   private EditBox texts;
   private EditBox interval;
   private EditBox suffixCmd;
   private EditBox prefixCmd;
   private EditBox hidePatterns;
   private EditBox keepPatterns;
   private EditBox skipTexts;
   private final List<Region> regions;
   private Region modeRegion;
   private Region runningRegion;
   private Region loopRegion;
   private Region antiSpamRegion;
   private Region settingsKeyRegion;
   private Region toggleKeyRegion;
   private Region chatKeyRegion;
   private Region keyBindsRegion;
   private String capturing;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private final Screen parent;

   public SettingsScreen() {
      this((Screen)null);
   }

   public SettingsScreen(Screen parent) {
      super(Component.literal("TabHelper settings"));
      this.regions = new ArrayList();
      this.parent = parent;
   }

   protected void init() {
      Config c = Config.get();
      this.pw = Math.min(620, this.width - 20);
      this.ph = Math.min(640, this.height - 20);
      this.px = (this.width - this.pw) / 2;
      this.py = (this.height - this.ph) / 2;
      int x = this.px + 184;
      int w = this.pw - 200;
      int y = this.py + 58;
      this.texts = this.field(x, y, w, Config.joinTexts(), 512);
      y += 26;
      this.interval = this.field(x, y, w, String.valueOf(c.intervalMs), 10);
      y += 26;
      this.suffixCmd = this.field(x, y, w, c.suffixCommand, 256);
      y += 26;
      this.prefixCmd = this.field(x, y, w, c.prefixCommand, 256);
      y += 26;
      this.settingsKeyRegion = this.region(x, y, w, 18, () -> this.capturing = "settings");
      y += 26;
      this.toggleKeyRegion = this.region(x, y, w, 18, () -> this.capturing = "toggle");
      y += 26;
      this.chatKeyRegion = this.region(x, y, w, 18, () -> this.capturing = "chat");
      y += 30;
      this.keyBindsRegion = this.region(this.px + 16, y, this.pw - 32, 20, () -> {
         this.apply();
         Minecraft.getInstance().gui.setScreen(new KeyBindsScreen(this));
      });
      y += 28;
      this.antiSpamRegion = this.region(this.px + 16, y, this.pw - 32, 20, () -> {
         Config.get().antiSpam = !Config.get().antiSpam;
         Config.save();
      });
      y += 28;
      this.hidePatterns = this.field(x, y, w, Config.join(c.hidePatterns), 512);
      y += 26;
      this.keepPatterns = this.field(x, y, w, Config.join(c.keepPatterns), 512);
      y += 26;
      this.skipTexts = this.field(x, y, w, Config.join(c.skipTexts), 512);
      y += 30;
      int bw = (this.pw - 44) / 3;
      this.modeRegion = this.region(this.px + 16, y, bw, 20, this::cycleMode);
      this.runningRegion = this.region(this.px + 22 + bw, y, bw, 20, () -> {
         Watcher.toggle();
         Config.save();
      });
      this.loopRegion = this.region(this.px + 28 + bw * 2, y, bw, 20, () -> {
         Config.get().loop = !Config.get().loop;
         Config.save();
      });
      y += 28;
      this.region(this.px + 16, y, (this.pw - 40) / 2, 22, () -> {
         this.apply();
         this.onClose();
      });
      this.region(this.px + 24 + (this.pw - 40) / 2, y, (this.pw - 40) / 2, 22, () -> {
         this.apply();
         Watcher.openChatWithCommand();
      });
   }

   private Region region(int x, int y, int w, int h, Runnable action) {
      Region r = new Region(x, y, w, h, action);
      this.regions.add(r);
      return r;
   }

   private EditBox field(int x, int y, int w, String value, int max) {
      EditBox box = new EditBox(this.font, x, y, w, 18, Component.literal(""));
      box.setMaxLength(max);
      box.setValue(value == null ? "" : value);
      this.addRenderableWidget(box);
      return box;
   }

   private void cycleMode() {
      Config c = Config.get();
      String var10001;
      switch (c.mode) {
         case "suffix" -> var10001 = "prefix";
         case "prefix" -> var10001 = "both";
         default -> var10001 = "suffix";
      }

      c.mode = var10001;
      Config.save();
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
      Config c = Config.get();
      g.fill(0, 0, this.width, this.height, -1879048192);
      g.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, 1426063360);
      g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, -14803416);
      g.fill(this.px, this.py, this.px + this.pw, this.py + 30, -13421750);
      g.text(this.font, "TabHelper — settings", this.px + 14, this.py + 10, -1);
      g.text(this.font, "Статус: " + (c.running ? "РАБОТАЕТ" : "ПАУЗА") + "   Отправлено: " + Watcher.sent() + "   Скрыто антиспамом: " + AntiSpam.hidden(), this.px + 14, this.py + 36, -11141291);
      int y = this.py + 64;
      this.label(g, "Тексты через ,", y);
      y += 26;
      this.label(g, "Интервал (мс)", y);
      y += 26;
      this.label(g, "Команда суффикса", y);
      y += 26;
      this.label(g, "Команда префикса", y);
      y += 26;
      this.label(g, "Клавиша настроек", y);
      y += 26;
      this.label(g, "Клавиша старт/пауза", y);
      y += 26;
      this.label(g, "Клавиша чат", y);
      y += 30;
      y += 28;
      this.button(g, this.antiSpamRegion, "Антиспам: " + onOff(c.antiSpam), mx, my);
      y += 28;
      this.label(g, "Скрывать если содержит", y);
      y += 26;
      this.label(g, "Всегда пропускать", y);
      y += 26;
      this.label(g, "Не отправлять тексты", y);
      y += 30;
      int bw = (this.pw - 44) / 3;
      Region var10002 = this.modeRegion;
      String var10003;
      switch (c.mode) {
         case "suffix" -> var10003 = "suffix";
         case "prefix" -> var10003 = "prefix";
         default -> var10003 = "оба";
      }

      this.button(g, var10002, "Кому: " + var10003, mx, my);
      this.button(g, this.runningRegion, "Таймер: " + onOff(c.running), mx, my);
      this.button(g, this.loopRegion, "Цикл: " + onOff(c.loop), mx, my);
      this.keyButton(g, this.settingsKeyRegion, "settings", c.settingsKey, mx, my);
      this.keyButton(g, this.toggleKeyRegion, "toggle", c.toggleKey, mx, my);
      this.keyButton(g, this.chatKeyRegion, "chat", c.chatKey, mx, my);
      this.button(g, this.keyBindsRegion, "Клавиши: назначить / отвязать", mx, my);

      for(Region r : this.regions) {
         if (r != this.modeRegion && r != this.runningRegion && r != this.loopRegion && r != this.antiSpamRegion && r != this.settingsKeyRegion && r != this.toggleKeyRegion && r != this.chatKeyRegion && r != this.keyBindsRegion) {
            String label = r == this.regions.get(this.regions.size() - 2) ? "Сохранить и закрыть" : "Открыть чат с командой";
            this.button(g, r, label, mx, my);
         }
      }

      g.text(this.font, this.capturing == null ? "Клик по клавише → нажми новую. Ваши сообщения антиспам не трогает." : "Нажми новую клавишу… (Esc — отмена)", this.px + 16, this.py + this.ph - 12, -11443);
      super.extractRenderState(g, mx, my, delta);
   }

   private void label(GuiGraphicsExtractor g, String text, int y) {
      g.text(this.font, text, this.px + 14, y + 5, -2236963);
   }

   private void button(GuiGraphicsExtractor g, Region r, String label, int mx, int my) {
      boolean hover = mx >= r.x && mx <= r.x + r.w && my >= r.y && my <= r.y + r.h;
      g.fill(r.x, r.y, r.x + r.w, r.y + r.h, hover ? -11908506 : -13487544);
      g.centeredText(this.font, label, r.x + r.w / 2, r.y + (r.h - 8) / 2, -1);
   }

   private void keyButton(GuiGraphicsExtractor g, Region r, String id, String keyName, int mx, int my) {
      boolean active = id.equals(this.capturing);
      boolean hover = mx >= r.x && mx <= r.x + r.w && my >= r.y && my <= r.y + r.h;
      g.fill(r.x, r.y, r.x + r.w, r.y + r.h, active ? -7706080 : (hover ? -11908506 : -13487544));
      g.centeredText(this.font, active ? "нажми клавишу…" : keyLabel(keyName), r.x + r.w / 2, r.y + (r.h - 8) / 2, active ? -11443 : -1);
   }

   private static String keyLabel(String name) {
      if (name != null && !name.isBlank()) {
         if (Config.isUnbound(name)) {
            return "без назначения";
         } else {
            try {
               String s = InputConstants.getKey(name).getDisplayName().getString();
               return s != null && !s.isBlank() ? s : name;
            } catch (RuntimeException var2) {
               return name;
            }
         }
      } else {
         return "—";
      }
   }

   private static String onOff(boolean v) {
      return v ? "ВКЛ" : "ВЫКЛ";
   }

   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (super.mouseClicked(click, doubled)) {
         return true;
      } else {
         for(Region r : this.regions) {
            if (r.hit((int)click.x(), (int)click.y())) {
               r.action.run();
               return true;
            }
         }

         return false;
      }
   }

   public boolean keyPressed(KeyEvent event) {
      if (this.capturing != null) {
         if (event.key() == 256) {
            this.capturing = null;
            return true;
         } else {
            InputConstants.Key k = InputConstants.getKey(event);
            if (k != null && k.getValue() >= 0 && k.getName() != null) {
               Config c = Config.get();
               switch (this.capturing) {
                  case "settings" -> c.settingsKey = k.getName();
                  case "toggle" -> c.toggleKey = k.getName();
                  case "chat" -> c.chatKey = k.getName();
               }

               Config.save();
            }

            this.capturing = null;
            return true;
         }
      } else {
         return super.keyPressed(event);
      }
   }

   private void apply() {
      Config c = Config.get();
      Config.setTexts(this.texts.getValue());
      c.intervalMs = parseInt(this.interval.getValue(), c.intervalMs);
      c.suffixCommand = this.suffixCmd.getValue();
      c.prefixCommand = this.prefixCmd.getValue();
      c.hidePatterns = Config.split(this.hidePatterns.getValue());
      c.keepPatterns = Config.split(this.keepPatterns.getValue());
      c.skipTexts = Config.split(this.skipTexts.getValue());
      Config.save();
   }

   private static int parseInt(String s, int fallback) {
      try {
         return Integer.parseInt(s.trim());
      } catch (NumberFormatException var3) {
         return fallback;
      }
   }

   public void onClose() {
      this.apply();
      Minecraft.getInstance().gui.setScreen(this.parent);
   }

   private static final class Region {
      final int x;
      final int y;
      final int w;
      final int h;
      final Runnable action;

      Region(int x, int y, int w, int h, Runnable action) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.action = action;
      }

      boolean hit(int mx, int my) {
         return mx >= this.x && mx <= this.x + this.w && my >= this.y && my <= this.y + this.h;
      }
   }
}
