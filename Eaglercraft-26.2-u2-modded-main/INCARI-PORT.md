# Incari-inspired client port for Eaglercraft 26.2 U2

Open Client from the pause menu or press F8 in a world. See
PORT-INVENTORY.md for implemented features, renderer changes and remaining work.

Schematics support .litematic, .schem and structure .nbt files. Missing blocks
appear as translucent textured models. Adjust opacity and outlines under
Schematics → Appearance. Fluids and block entities use a glass fallback.

Use JDK 25 and run ./gradlew :game:compileJava :game:processResources for
Java and resource checks. Follow GUIDE.md for a browser build and rebuild the
assets EPK. The archive contains source, not compiled HTML.

Incari licenses and font notices are included under incari-licenses and
game/src/main/resources/assets/incari/font. Browser rendering and gameplay
require in-game verification. Multiplayer automation and server-restriction
bypass features remain excluded.
