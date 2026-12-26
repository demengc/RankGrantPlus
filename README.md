# RankGrant+

RankGrant+ lets staff grant ranks through menus, choosing the rank, duration, and reason. Temporary
ranks are removed when they expire.

Downloads, setup, commands, permissions, and configuration are covered on the [SpigotMC
page](https://www.spigotmc.org/resources/63403/).

## Requirements

- Spigot or Paper for the latest Minecraft version. Older versions are not supported.
- Java 25
- [Vault](https://www.spigotmc.org/resources/34315/) and a permission plugin that supports it

## Development

Building needs Maven and JDK 25. Newer JDKs don't work with the Lombok version in `pom.xml`. If you
use [mise](https://mise.jdx.dev/), `mise install` installs the right JDK.

```bash
git clone https://github.com/demengc/RankGrantPlus.git
cd RankGrantPlus
mvn package
```

The plugin is `target/RankGrantPlus-<version>.jar`. The `original-` JAR next to it lacks the bundled
libraries and won't run on a server.

Commands, menus, configuration files, and most utilities come from
[PluginBase](https://demeng.gitbook.io/pluginbase). The code is in
`src/main/java/dev/demeng/rankgrantplus`:

| Path | Contents |
|---|---|
| `RankGrantPlus.java` | Startup, configuration files, and the Vault hook |
| `commands` | The `/grant` and `/rankgrantplus` commands |
| `menus` | The rank, duration, reason, and confirmation menus, in that order |
| `tasks` | Removing expired ranks |
| `util` | Menu items from configuration, and default commands for each permission plugin |

When you change something, keep existing servers working:

- **Active grants:** grants in `data.yml` from earlier versions must still load and expire on time.
- **Permission plugins:** `SupportedPermissionPlugin` lists the plugins whose grant commands are
  filled in on first start. Others work, but the server owner has to enter the commands.
- **Configuration files:** servers keep their old files after an update. If a change makes old files
  unusable, raise `config-version` in the file and its constant in `RankGrantPlus.java`. The plugin
  then refuses to load older files.
- **Minecraft updates:** update `spigot-api` in `pom.xml` and `api-version` in `plugin.yml`, then
  test on both Spigot and Paper.

## Contributing

Bug reports and pull requests are welcome. For larger changes, open an issue first. You can also ask
questions on [Discord](https://demeng.dev/discord).

## License

[MIT](LICENSE.txt)
