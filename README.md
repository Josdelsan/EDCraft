# EDCraft

EDCraft is a Minecraft mod that adds Electronic Digital Circuits components to the game.

This mod simplifies the creation of digital circuits in Minecraft, changing the way the player interacts with redstone. It is the perfect environment to learn about digital circuits and logic gates from the simplicity of Minecraft. It also serves as a tool to create complex redstone contraptions in a more compact and easier way.

## Development setup

Targets **Minecraft Java 26.3**, **Fabric**, and **Java 25**. Other releases are not claimed compatible until tested.

From a Bash terminal on Linux:

```bash
./dev setup       # Install project-local mise and the pinned Temurin JDK
./dev build       # Build the JAR and run server-side game tests
./dev client      # Launch Minecraft with EDCraft
./dev code        # Open isolated VSCodium with the development JDK
```

`dev` keeps mise, Java, Gradle downloads, and editor state under ignored `.dev/`, without changing shell startup files or system Java. The game uses `run/client`; a local server uses `run/server`. Neither uses Prism Launcher data. Build artifacts are in `build/libs/`.

The isolated VSCodium instance needs `redhat.java` and optionally `vscjava.vscode-java-debug` from Open VSX. Generate debugger launch configurations with `./dev vscode`; select **Minecraft Client** in Run and Debug. No system Gradle or Fabric player installer is required.

### Tests

```bash
./dev test          # In-game tests for gates (truth tables, signal direction, drops, pistons, placement), flip-flops and clock
./dev client-test   # Automated graphical client/world smoke test and screenshot
./dev server        # Dedicated server, separate from the client instance
```

Server/game tests require agreeing to the [Minecraft EULA](https://aka.ms/MinecraftEULA). For a new installation, opt in with `./dev build -PacceptEula=true`, or set `acceptEula=true` in the local `.dev/gradle-home/gradle.properties`. A normal dedicated server separately uses `run/server/eula.txt`. Client tests need a graphical session; they create disposable worlds rather than opening your saves.

Run test/build commands sequentially: Loom recreates shared automated-test directories during launch setup. Client screenshots are under `build/run/clientGameTest/screenshots/` and may be removed by the next test setup.

Minecraft dependencies are pinned in `gradle.properties`; Java is pinned in `mise.toml`. To select a newer Java patch, use `./dev mise use --path mise.toml --pin java@temurin-<exact-version>`. Keep Java's major version aligned with Minecraft and Gradle requirements. Use an upgrade branch or work directly on your chosen development branch, then test before widening the Minecraft requirement in `fabric.mod.json`.

To uninstall the local environment, stop Minecraft, close the isolated editor, and run `./dev --stop` before removing `.dev/`, `.gradle/`, `build/`, and optionally `run/`. **Back up test worlds and any local notes under `.dev/` first.** Keep `gradle/`, `gradlew*`, `dev`, and `mise.toml`; these are project tooling, not installed caches. Leave Prism and normal editor configuration alone.

## Contributing

If you want to contribute to this project, you can fork this repository and submit a pull request. You can also open an issue if you find a bug or have a suggestion. This mod is in early development, so any help is appreciated.

This mod is created using the [Fabric](https://fabricmc.net/) modding toolchain. You can find more information in the [Fabric developer documentation](https://docs.fabricmc.net/develop/).

## License

EDCraft is released under the [MIT License](LICENSE).

## Roadmap

These are features that will be added before the first release. Their order might change (visual changes are prone to be done in a different order).

- [x] Add basic logic gate blocks (NOT, AND, OR, XOR).
- [x] Add simple bistable blocks (D, T, JK, RS).
- [ ] Allow bistable blocks to change tick delay.
- [x] Refactor gates visual appearance.
- [ ] Add crafting recipes for all blocks.
