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

## Known differences

Written here as they are found; anything not verified in game is marked "to be checked".
