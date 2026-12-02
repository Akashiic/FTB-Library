# FTB Library on Forge 1.7.10: how the port is done

This branch (`1.7.10`) ports FTB Library (upstream `dev`, MC 26.1.2, NeoForge/Fabric) to Forge 1.7.10 for private
tests in the TEOF modpack, as the base of the FTB Teams and FTB Chunks ports (Akashiic/FTB-Teams,
Akashiic/FTB-Chunks). Upstream is "All Rights Reserved" (Feed The Beast Ltd): this port is not for public packs.

## Build

* GTNH convention (RetroFuturaGradle), the same setup as Kunftig: `./gradlew build`.
* `enableModernJavaSyntax = jvmDowngrader`: the upstream code stays modern Java (records, `List.of`, switch
  expressions, `var`); JVM Downgrader turns it into Java 8 bytecode. The Java 9+ library calls go to stubs that
  GTNHLib downloads at launch (`jvmdowngrader-java-api` 1.3.5 for GTNHLib 0.12.11, the TEOF version).
  `scripts/check-jvmdg-stubs.sh` checks, after a build, that every stub the jar calls exists in that version.
* GTNHLib 0.12.11 also downloads, at launch, **Brigadier 1.0.18**, **DataFixerUpper-J8 10.0.21** (`Codec`,
  `RecordCodecBuilder`, `JsonOps`, `DataResult`) and **fastutil 8.5.18**: the upstream code using them compiles as is.
* In a container where Maven Central answers HTTP 429, pass an init script that puts Google's mirror of Central first.

## Layout while porting

* `src/upstream/java`: the upstream sources, **not compiled**. Each class is moved with `git mv` into
  `src/main/java` when it is ported, so the history follows the file and the build stays green.
* What FTB Teams and FTB Chunks do not use (NBT editor, currencies, fluids, docs mod...) stays there and is deleted
  at the end.
* `dev.ftb.mods.ftblibrary.modern`: 1.7.10 versions of the modern Minecraft types the upstream code is written
  against, in a package tree that mirrors `net.minecraft` (`modern.network.chat.Component` for
  `net.minecraft.network.chat.Component`, ...). Porting a class is then mostly changing imports.

## Modern type -> 1.7.10

| Upstream (26.1.2) | Here |
|---|---|
| `Identifier` | `net.minecraft.util.ResourceLocation` |
| `Component`, `MutableComponent`, `Style`, `TextColor` | `modern.network.chat.*`: the modern model (RGB colors included), turned into `IChatComponent` for chat and network, drawn segment by segment in GUIs |
| `ChatFormatting` | `modern.ChatFormatting` (the modern enum, RGB values, `toVanilla()` to `EnumChatFormatting`) |
| `GuiGraphicsExtractor` | `modern.client.gui.GuiGraphics` (GL11/Tessellator: fill, blit, text, scissor stack, pose, items, tooltips) |
| `Font`, `StringSplitter` | `modern.client.gui.Font` over `FontRenderer` (styled widths, trimming, word wrap, piece-by-piece drawing) |
| `FormattedText`, `FormattedCharSequence`, `Language` | `modern.network.chat.FormattedText`, `modern.util.FormattedCharSequence`, `modern.locale.Language` (over `StatCollector`) |
| `NbtOps` | `modern.nbt.NbtOps` (DFU `DynamicOps` over 1.7.10 NBT; long arrays become lists of longs) |
| `StreamCodec`, `ByteBufCodecs`, `FriendlyByteBuf`, `CustomPacketPayload` | `modern.network.*`, over one `FMLEventChannel` per mod |
| `KeyMapping`, GLFW/`InputConstants` key codes | `KeyBinding`, LWJGL 2 `Keyboard`/`Mouse` codes |
| `CompoundTag`, `ListTag` | `NBTTagCompound`, `NBTTagList` |
| `ServerPlayer`, `Player`, `Level` | `EntityPlayerMP`, `EntityPlayer`, `World` |
| Brigadier commands, `CommandSourceStack` | Brigadier (from GTNHLib) + a bridge to 1.7.10 `ICommand` |
| `ItemStack.EMPTY` | `null` (1.7.10 has no empty stack) |
| `ResourceKey<Level>` (dimensions) | `modern.resources.ResourceKey` + `modern.world.level.Level`: vanilla ids for the three vanilla dimensions, `<mod id>:<dimension name>` for mods' (same on both sides) |
| `ChunkPos`, `BlockPos`, `Vec3`, `Mth`, `Util` | `modern.world.level.ChunkPos`, `modern.core.BlockPos`, `modern.world.phys.Vec3`, `modern.util.*` |
| `NameAndId`, `UUIDUtil`, `Permissions` | `modern.server.players.NameAndId`, `modern.core.UUIDUtil`, `modern.server.permissions.Permissions` (op levels 0 to 4) |
| `CommandSourceStack`, `Commands`, argument types | `modern.commands.*` (Brigadier from GTNHLib; `BrigadierCommands` turns each root literal into a 1.7.10 command) |
| `InteractionResult` | `modern.world.InteractionResult` |
| `KeyMapping`, `InputConstants`, `KeyEvent`, `CharacterEvent` | `modern.client.*` over `KeyBinding` and LWJGL 2 |

`scripts/port_imports.py` does the mechanical part of these mappings (imports, type names, client field names such as
`mc.player` -> `mc.thePlayer`, GLFW key codes, NBT setters on obvious receivers). Run it on a file after moving it
from `src/upstream`, then fix what remains by hand; it is reused for FTB Teams and FTB Chunks.

## Known differences

Anything not verified in game is "to be checked".

* **Messages above the hotbar**: `ServerCompat.displayClientMessage(player, message, true)` sends `OverlayMessagePacket`;
  the client shows it as 1.7.10 shows "now playing" record text (1.7.10 servers have no action bar packet).
* **GUI sprites**: icon ids that are not block or item sprites (`ftblibrary:icons/accept`) are drawn from their texture
  file `<namespace>:textures/<path>.png` (1.7.10 has no GUI atlas).
* **Resource reload listeners** (sidebar buttons, entity icons) are registered at load complete, once client configs
  are read: 1.7.10 runs a listener as soon as it is registered.
* **Sidebar buttons** show in the survival and the creative inventory, in two places: the buttons listed in the client
  config `sidebar.inventory_column` (default FTB Chunks' map and claim manager) in a column left of the window, under
  AkashInvButtons' Quests or Redeem button when present; all the others in upstream's corner group
  (`sidebar.position`, top left by default), 17 px apart, kept off the inventory and under NotEnoughItems' utility
  buttons when NEI shows them (read by reflection, NEI stays optional). NEI's panels already keep clear of every button
  of the screen.
* `modern.world.phys.Vec3` has public `x`/`y`/`z` fields and accessors, as the modern class.
* Verified in a dev client (Xvfb, Mesa): the sidebar column, FTB Teams' screen and FTB Chunks' screens draw. In the
  TEOF 6.7 modpack (single player): the map buttons stand under AkashInvButtons' Redeem and Quests, the other sidebar
  buttons at the top left.

* **Not ported** (FTB Teams and FTB Chunks do not use them): the NBT editor and `/ftblibrary nbtedit`, the item, fluid,
  image and entity-face pickers of the config screens, WebP icons, the multiline text box, inline images in text,
  container menu screens, the creative tab item, the dev test screen. Their sources stay in `src/upstream`.
* **Sidebar buttons** are split on the inventory screen (the TEOF layout): the map buttons in a column under
  AkashInvButtons' Quests button, the rest in a corner group laid out in rows, instead of upstream's grid edited by
  dragging, on every container screen. Button files are found by scanning the mods'
  jars, since 1.7.10 cannot list resources. To be checked in game.
* **Client permission level**: 1.7.10 clients do not know their op level, so the server sends it at login and when it
  changes (`SyncClientPermissionPacket`); upstream's client-side checks read it. The server still checks every action.
* **Chat** has only 16 colours and no copy-to-clipboard: RGB colours become the nearest legacy colour and
  copy-to-clipboard becomes suggest-command. GUIs draw RGB colours exactly.
* **Toasts** are drawn by FTB Library itself (1.7.10 has none), with the achievement popup frame.
* **Cursors**: LWJGL 2 has no system cursors, so the cursor shape does not change over widgets.
* **Game stages** fall back to player tags kept in the player's persisted Forge data.
* **Entity icons**: 1.7.10 entity names are mapped to modern ids to find upstream's face images; textures referenced
  by upstream's JSON faces that do not exist in 1.7.10 fall back to the generic faces. To be checked in game.
* **Skins** are 64x32 in 1.7.10; face icons use that layout, and profiles without skin data are filled from the
  session server off the game thread.
