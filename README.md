# Monsters Nearby

Outlines the monsters that are keeping you from sleeping and tells you what they are.

When a bed answers "You may not rest now; there are monsters nearby", Monsters Nearby shows you which ones:

- every monster that keeps you awake is outlined for ten seconds, also through walls and floors,
- the message above the hotbar names them: "You may not rest now; nearby: Zombie ×2, Creeper".

It is client side only and works on any server, vanilla included: it looks at the mobs the server already sends your
game, in the same box around the bed that the server searches (8 blocks to each side, 5 up and down), and the outline
is drawn by your game alone (the monsters get no Glowing effect, other players see nothing).

Settings are in `config/monstersnearby-client.toml`: highlight on/off, highlight seconds and color, message on/off and
how many kinds of monster it names.

Requires [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```
