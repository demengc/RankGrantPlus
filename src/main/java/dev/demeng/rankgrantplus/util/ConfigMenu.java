/*
 * MIT License
 *
 * Copyright (c) 2026 Demeng Chen
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.demeng.rankgrantplus.util;

import dev.demeng.pluginbase.Common;
import dev.demeng.pluginbase.menu.layout.Menu;
import dev.demeng.pluginbase.menu.model.MenuButton;
import dev.demeng.rankgrantplus.RankGrantPlus;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

/**
 * Utility for building a new menu from config.
 */
public class ConfigMenu extends Menu {

  private static final String BASE_PATH = "menus.";

  private final RankGrantPlus i;
  private final Player issuer;
  @Getter(AccessLevel.PROTECTED) private final String path;

  /**
   * Creates a new menu from config.
   *
   * @param i                 The instance of the main class
   * @param issuer            The player using the menu
   * @param name              The name of the menu in settings.yml
   * @param titlePlaceholders The placeholders for the menu title
   */
  protected ConfigMenu(RankGrantPlus i, Player issuer, String name,
      UnaryOperator<String> titlePlaceholders) {
    super(i.getSettings().getInt(BASE_PATH + name + ".size"),
        titlePlaceholders.apply(
            Objects.requireNonNull(i.getSettings().getString(BASE_PATH + name + ".title"),
                "Menu title is null: " + name)));

    this.i = i;
    this.issuer = issuer;
    this.path = BASE_PATH + name + ".";
  }

  /**
   * Creates a button from config. An invalid button is reported and left out, so that one mistake
   * does not make the whole menu unusable.
   *
   * @param section      The section of the button in settings.yml or ranks.yml
   * @param placeholders The placeholders for the name and lore, or null if there are none
   * @param consumer     The action to run on click
   * @return The button, or empty if it is invalid
   */
  protected Optional<MenuButton> createButton(ConfigurationSection section,
      UnaryOperator<String> placeholders, Consumer<InventoryClickEvent> consumer) {

    try {
      final MenuButton button = MenuButton.create(section, placeholders, consumer);

      if (button.getSlot() >= getInventory().getSize()) {
        throw new IllegalArgumentException("Slot " + section.getInt("slot")
            + " does not fit in a menu with " + getInventory().getSize() + " slots");
      }

      return Optional.of(button);

    } catch (IllegalArgumentException ex) {
      final String file = section.getRoot() == i.getRanks() ? "ranks.yml" : "settings.yml";
      Common.error(null, "Invalid menu item '" + section.getCurrentPath() + "' in " + file + ": "
          + ex.getMessage(), false, issuer);
      return Optional.empty();
    }
  }
}
