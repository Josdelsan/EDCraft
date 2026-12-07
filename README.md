<div align="center">

<img src="src/main/resources/assets/edcraft/icon.png" alt="EDCraft icon" width="120">

# EDCraft

![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-3c3c3c)
![Fabric](https://img.shields.io/badge/Loader-Fabric-3c3c3c)
![Java 25](https://img.shields.io/badge/Java-25-3c3c3c)
[![License: MIT](https://img.shields.io/badge/License-MIT-3c3c3c)](LICENSE)

</div>

EDCraft is a Minecraft mod that adds Electronic Digital Circuits components to the game.

This mod simplifies the creation of digital circuits in Minecraft, changing the way the player interacts with redstone. It is the perfect environment to learn about digital circuits and logic gates from the simplicity of Minecraft. It also serves as a tool to create complex redstone contraptions in a more compact and easier way.

## Blocks

| Block | Inputs | Behaviour |
|---|---|---|
| NOT gate | Back | Inverts the input |
| AND, OR, XOR gates | Sides | Combine both inputs |
| D flip-flop | Clock, D | Stores D |
| T flip-flop | Clock, T | Toggles while T is on |
| JK flip-flop | Clock, J, K | J sets, K resets, both toggle |
| RS flip-flop | Clock, S, R | S sets, R resets, both hold |
| Clock | None | Square wave on all faces; right click to change its speed (1, 2, 4, 10 or 20 ticks) |

Gates and flip-flops output from the front. Flip-flops take the clock from the back, their data from the sides, and change on the rising edge.

## Installation

EDCraft requires Minecraft 26.3, [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or later, [Fabric API](https://modrinth.com/mod/fabric-api) and Java 25.

Place the EDCraft and Fabric API JARs in the `mods` folder. On multiplayer, both the server and every player need them.

## Development

From a Bash terminal on Linux:

```bash
./dev setup                       # Install a project-local JDK
./dev build -PacceptEula=true     # Build the JAR into build/libs and run the game tests
./dev client                      # Launch Minecraft with EDCraft
./dev client-test                 # Run the graphical smoke test
```

The `-PacceptEula=true` flag means you accept the [Minecraft EULA](https://aka.ms/MinecraftEULA), which the game tests require. Run `./dev help` to list all commands.

## Contributing

Contributions are welcome. Open an issue to report a bug or suggest a feature, or fork the repository and submit a pull request.

## License

EDCraft is released under the [MIT License](LICENSE).
