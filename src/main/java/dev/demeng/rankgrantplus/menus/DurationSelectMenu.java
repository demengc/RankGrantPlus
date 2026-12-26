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

package dev.demeng.rankgrantplus.menus;

import dev.demeng.pluginbase.DynamicPlaceholders;
import dev.demeng.pluginbase.cooldown.Cooldown;
import dev.demeng.pluginbase.menu.model.MenuButton;
import dev.demeng.rankgrantplus.RankGrantPlus;
import dev.demeng.rankgrantplus.util.ConfigMenu;
import dev.demeng.rankgrantplus.util.Utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

/**
 * The menu for selecting the grant duration.
 */
public class DurationSelectMenu extends ConfigMenu {

  // The map of the duration options and its equivalent value in seconds.
  private static final Map<String, Long> OPTIONS = new HashMap<>();

  static {
    OPTIONS.put("add-minute", 60L);
    OPTIONS.put("add-hour", 3600L);
    OPTIONS.put("add-day", 86400L);
    OPTIONS.put("add-week", 604800L);

    OPTIONS.put("subtract-minute", -60L);
    OPTIONS.put("subtract-hour", -3600L);
    OPTIONS.put("subtract-day", -86400L);
    OPTIONS.put("subtract-week", -604800L);
  }

  // The buttons before placeholders are set, since the duration changes while the menu is open.
  private final List<MenuButton> templates = new ArrayList<>();
  private final Cooldown updateCooldown = Cooldown.of(180, TimeUnit.MILLISECONDS);

  private long currentSeconds = 0;
  private final Placeholders placeholders;

  DurationSelectMenu(RankGrantPlus i, Player issuer, OfflinePlayer target, String rank) {
    super(i, issuer, "duration-select", str -> str.replace("%target%",
        Objects.requireNonNull(target.getName(), "Target name is null")));

    this.placeholders = new Placeholders(
        target.getName(), Utils.getRankName(rank), "Permanent");

    for (Map.Entry<String, Long> option : OPTIONS.entrySet()) {

      final ConfigurationSection section = i.getSettings()
          .getConfigurationSection("menus.duration-select." + option.getKey());

      if (section != null) {
        createButton(section, null, event -> {
          updateCurrentDuration(option.getValue());
          reload();
          issuer.updateInventory();
        }).ifPresent(templates::add);
      }
    }

    createButton(Objects.requireNonNull(
            i.getSettings().getConfigurationSection("menus.duration-select.continue")), null,
        event -> new ReasonSelectMenu(i, issuer, target, rank, currentSeconds).open(issuer))
        .ifPresent(templates::add);

    reload();
  }

  private void reload() {
    for (MenuButton template : templates) {
      addButton(template.getSlot(), placeholders.replace(template.getStack()),
          template.getConsumer());
    }
  }

  private void updateCurrentDuration(long secondsToAdd) {

    if (!updateCooldown.test()) {
      return;
    }

    currentSeconds += secondsToAdd;

    if (currentSeconds < 0) {
      currentSeconds = 0;
    }

    placeholders.setDuration(Utils.formatDuration(currentSeconds));
  }

  @Data
  @AllArgsConstructor
  public class Placeholders implements DynamicPlaceholders {

    private String target;
    private String rank;
    private String duration;

    @Override
    public String setPlaceholders(String str) {
      return str
          .replace("%target%", target)
          .replace("%rank%", rank)
          .replace("%duration%", duration);
    }
  }
}
