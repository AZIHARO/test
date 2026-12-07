package ru.tabhelper;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class KeyBindsScreen extends Screen {
   private final List<Region> regions = new ArrayList();
   private final Screen parent;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private Region settingsRegion;
   private Region toggleRegion;
   private Region chatRegion;
   private Region unbindSettingsRegion;
   private Region unbindToggleRegion;
   private Region unbindChatRegion;
   private Region backRegion;
   private String capturing;

   public KeyBindsScreen(Screen parent) {
      super(Component.literal("TabHelper — клавиши"));
      this.parent = parent;
   }

   protected void init() {
      this.regions.clear();
      this.pw = Math.min(480, this.width - 20);
      this.ph = Math.min(250, this.height - 20);
      this.px = (this.width - this.pw) / 2;
      this.py = (this.height - this.ph) / 2;
      int x = this.px + 20;
      int w = this.pw - 40;
      int y = this.py + 68;
      this.settingsRegion = this.region(x, y, w - 96, 20, () -> this.capturing = "settings");
      this.unbindSettingsRegion = this.region(x + w - 90, y, 90, 20, () -> this.unbind("settings"));
      y += 36;
      this.toggleRegion = this.region(x, y, w - 96, 20, () -> this.capturing = "toggle");
      this.unbindToggleRegion = this.region(x + w - 90, y, 90, 20, () -> this.unbind("toggle"));
      y += 36;
      this.chatRegion = this.region(x, y, w - 96, 20, () -> this.capturing = "chat");
      this.unbindChatRegion = this.region(x + w - 90, y, 90, 20, () -> this.unbind("chat"));
      this.backRegion = this.region(x, this.py + this.ph - 46, w, 22, this::onClose);
   }

   private Region region(int x, int y, int w, int h, Runnable action) {
      Region r = new Region(x, y, w, h, action);
      this.regions.add(r);
      return r;
   }

   public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
      Config c = Config.get();
      g.fill(0, 0, this.width, this.height, -1879048192);
      g.fill(this.px - 3, this.py - 3, this.px + this.pw + 3, this.py + this.ph + 3, 1426063360);
      g.fill(this.px, this.py, this.px + this.pw, this.py + this.ph, -14803416);
      g.fill(this.px, this.py, this.px + this.pw, this.py + 30, -13421750);
      g.text(this.font, "TabHelper — назначение клавиш", this.px + 14, this.py + 10, -1);
      this.keyRow(g, "Клавиша настроек", "settings", this.settingsRegion, c.settingsKey, mx, my);
      this.keyRow(g, "Клавиша старт/пауза", "toggle", this.toggleRegion, c.toggleKey, mx, my);
      this.keyRow(g, "Клавиша чат", "chat", this.chatRegion, c.chatKey, mx, my);
      this.button(g, this.backRegion, "Назад", mx, my);
      g.text(this.font, this.capturing == null ? "Клик по клавише → нажми новую. «Отвязать» убирает назначение." : "Нажми новую клавишу… (Esc — отмена)", this.px + 20, this.py + this.ph - 12, -11443);
      super.extractRenderState(g, mx, my, delta);
   }

   private void keyRow(GuiGraphicsExtractor g, String label, String id, Region key, String value, int mx, int my) {
      g.text(this.font, label, this.px + 20, key.y - 12, -2236963);
      boolean active = id.equals(this.capturing);
      boolean hover = mx >= key.x && mx <= key.x + key.w && my >= key.y && my <= key.y + key.h;
      g.fill(key.x, key.y, key.x + key.w, key.y + key.h, active ? -7706080 : (hover ? -11908506 : -13487544));
      g.centeredText(this.font, active ? "нажми клавишу…" : keyLabel(value), key.x + key.w / 2, key.y + (key.h - 8) / 2, active ? -11443 : -1);
      Region var10000;
      switch (id) {
         case "settings" -> var10000 = this.unbindSettingsRegion;
         case "toggle" -> var10000 = this.unbindToggleRegion;
         default -> var10000 = this.unbindChatRegion;
      }

      Region unbind = var10000;
      this.button(g, unbind, "Отвязать", mx, my);
   }

   private void button(GuiGraphicsExtractor g, Region r, String label, int mx, int my) {
      boolean hover = mx >= r.x && mx <= r.x + r.w && my >= r.y && my <= r.y + r.h;
      g.fill(r.x, r.y, r.x + r.w, r.y + r.h, hover ? -11908506 : -13487544);
      g.centeredText(this.font, label, r.x + r.w / 2, r.y + (r.h - 8) / 2, -1);
   }

   static String keyLabel(String name) {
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

   private void assign(String id, String name) {
      Config c = Config.get();
      switch (id) {
         case "settings" -> c.settingsKey = name;
         case "toggle" -> c.toggleKey = name;
         case "chat" -> c.chatKey = name;
      }

      Config.save();
   }

   private void unbind(String id) {
      this.assign(id, "none");
      this.capturing = null;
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
               this.assign(this.capturing, k.getName());
            }

            this.capturing = null;
            return true;
         }
      } else {
         return super.keyPressed(event);
      }
   }

   public void onClose() {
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
