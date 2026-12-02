#!/usr/bin/env python3
"""
Mechanical part of porting an upstream (MC 26.1) class to the 1.7.10 port: rewrites imports and the type names
that map one to one (see docs/PORT-1.7.10.md). What remains (method names that differ, logic) is done by hand.
Usage: python3 scripts/port_imports.py <file.java>...
"""
import re
import sys

M = 'dev.ftb.mods.ftblibrary.modern'

# import -> replacement import (None: drop)
IMPORTS = {
    'net.minecraft.network.chat.Component': f'{M}.network.chat.Component',
    'net.minecraft.network.chat.MutableComponent': f'{M}.network.chat.MutableComponent',
    'net.minecraft.network.chat.Style': f'{M}.network.chat.Style',
    'net.minecraft.network.chat.TextColor': f'{M}.network.chat.TextColor',
    'net.minecraft.network.chat.ClickEvent': f'{M}.network.chat.ClickEvent',
    'net.minecraft.network.chat.HoverEvent': f'{M}.network.chat.HoverEvent',
    'net.minecraft.network.chat.FormattedText': f'{M}.network.chat.FormattedText',
    'net.minecraft.network.chat.ComponentSerialization': f'{M}.network.chat.ComponentSerialization',
    'net.minecraft.network.chat.CommonComponents': f'{M}.network.chat.CommonComponents',
    'net.minecraft.network.chat.contents.PlainTextContents': f'{M}.network.chat.PlainTextContents',
    'net.minecraft.network.chat.contents.TranslatableContents': f'{M}.network.chat.TranslatableContents',
    'net.minecraft.ChatFormatting': f'{M}.ChatFormatting',
    'net.minecraft.util.FormattedCharSequence': f'{M}.util.FormattedCharSequence',
    'net.minecraft.locale.Language': f'{M}.locale.Language',
    'net.minecraft.util.Mth': f'{M}.util.Mth',
    'net.minecraft.util.Util': f'{M}.util.Util',
    'net.minecraft.Util': f'{M}.util.Util',
    'net.minecraft.network.codec.StreamCodec': f'{M}.network.codec.StreamCodec',
    'net.minecraft.network.codec.ByteBufCodecs': f'{M}.network.codec.ByteBufCodecs',
    'net.minecraft.network.FriendlyByteBuf': f'{M}.network.FriendlyByteBuf',
    'net.minecraft.network.RegistryFriendlyByteBuf': f'{M}.network.FriendlyByteBuf',
    'net.minecraft.nbt.NbtOps': f'{M}.nbt.NbtOps',
    'net.minecraft.core.BlockPos': f'{M}.core.BlockPos',
    'net.minecraft.core.Vec3i': f'{M}.core.Vec3i',
    'net.minecraft.core.UUIDUtil': f'{M}.core.UUIDUtil',
    'net.minecraft.world.level.ChunkPos': f'{M}.world.level.ChunkPos',
    'net.minecraft.world.level.Level': f'{M}.world.level.Level',
    'net.minecraft.resources.ResourceKey': f'{M}.resources.ResourceKey',
    'net.minecraft.core.registries.Registries': f'{M}.core.registries.Registries',
    'net.minecraft.resources.Identifier': 'net.minecraft.util.ResourceLocation',
    'net.minecraft.client.gui.GuiGraphicsExtractor': f'{M}.client.gui.GuiGraphics',
    'net.minecraft.client.gui.Font': f'{M}.client.gui.Font',
    'net.minecraft.world.phys.Vec3': f'{M}.world.phys.Vec3',
    'net.minecraft.nbt.CompoundTag': 'net.minecraft.nbt.NBTTagCompound',
    'net.minecraft.nbt.ListTag': 'net.minecraft.nbt.NBTTagList',
    'net.minecraft.nbt.Tag': 'net.minecraft.nbt.NBTBase',
    'net.minecraft.nbt.StringTag': 'net.minecraft.nbt.NBTTagString',
    'net.minecraft.server.level.ServerPlayer': 'net.minecraft.entity.player.EntityPlayerMP',
    'net.minecraft.world.entity.player.Player': 'net.minecraft.entity.player.EntityPlayer',
    'net.minecraft.world.entity.Entity': 'net.minecraft.entity.Entity',
    'net.minecraft.world.item.ItemStack': 'net.minecraft.item.ItemStack',
    'net.minecraft.world.item.Item': 'net.minecraft.item.Item',
    'net.minecraft.util.StringRepresentable': f'{M}.util.StringRepresentable',
    'net.minecraft.network.protocol.common.custom.CustomPacketPayload': f'{M}.network.protocol.CustomPacketPayload',
    'net.minecraft.client.KeyMapping': f'{M}.client.KeyMapping',
    'com.mojang.blaze3d.platform.InputConstants': f'{M}.client.InputConstants',
    'net.minecraft.client.resources.language.I18n': 'net.minecraft.client.resources.I18n',
    'com.mojang.util.UndashedUuid': f'{M}.util.UndashedUuid',
    'net.minecraft.world.InteractionResult': f'{M}.world.InteractionResult',
    'net.minecraft.client.input.KeyEvent': f'{M}.client.input.KeyEvent',
    'net.minecraft.client.gui.screens.Screen': 'net.minecraft.client.gui.GuiScreen',
    'com.mojang.blaze3d.platform.Window': f'{M}.client.Window',
    'net.minecraft.client.player.LocalPlayer': 'net.minecraft.client.entity.EntityClientPlayerMP',
    'net.minecraft.client.multiplayer.ClientLevel': 'net.minecraft.client.multiplayer.WorldClient',
    'net.minecraft.client.gui.screens.ChatScreen': 'net.minecraft.client.gui.GuiChat',
    'net.minecraft.util.ExtraCodecs': f'{M}.util.ExtraCodecs',
    'net.minecraft.commands.CommandSourceStack': f'{M}.commands.CommandSourceStack',
    'net.minecraft.commands.Commands': f'{M}.commands.Commands',
    'net.minecraft.commands.arguments.EntityArgument': f'{M}.commands.arguments.EntityArgument',
    'net.minecraft.commands.arguments.GameProfileArgument': f'{M}.commands.arguments.GameProfileArgument',
    'net.minecraft.commands.arguments.DimensionArgument': f'{M}.commands.arguments.DimensionArgument',
    'net.minecraft.commands.arguments.ColorArgument': f'{M}.commands.arguments.ColorArgument',
    'net.minecraft.commands.arguments.coordinates.BlockPosArgument': f'{M}.commands.arguments.BlockPosArgument',
    'net.minecraft.commands.arguments.coordinates.ColumnPosArgument': f'{M}.commands.arguments.ColumnPosArgument',
    'net.minecraft.server.permissions.Permissions': f'{M}.server.permissions.Permissions',
    'net.minecraft.server.players.NameAndId': f'{M}.server.players.NameAndId',
    'net.minecraft.commands.SharedSuggestionProvider': f'{M}.commands.SharedSuggestionProvider',
    'net.minecraft.IdentifierException': None,
    'net.minecraft.client.renderer.Rect2i': f'{M}.client.renderer.Rect2i',
    'org.slf4j.Logger': 'org.apache.logging.log4j.Logger',
    'org.slf4j.LoggerFactory': 'org.apache.logging.log4j.LogManager',
    'net.minecraft.sounds.SoundEvents': f'{M}.sounds.SoundEvents',
    'net.minecraft.sounds.SoundEvent': f'{M}.sounds.SoundEvent',
    'net.minecraft.client.input.CharacterEvent': f'{M}.client.input.CharacterEvent',
    'net.minecraft.server.level.ServerLevel': 'net.minecraft.world.WorldServer',
    'net.minecraft.world.InteractionHand': f'{M}.world.InteractionHand',
    'net.minecraft.core.GlobalPos': f'{M}.core.GlobalPos',
    'net.minecraft.client.DeltaTracker': f'{M}.client.DeltaTracker',
    'org.joml.Matrix3x2fStack': None,
    'net.minecraft.world.entity.LivingEntity': 'net.minecraft.entity.EntityLivingBase',
    'net.minecraft.world.level.block.Block': 'net.minecraft.block.Block',
    'net.minecraft.world.level.LevelAccessor': 'net.minecraft.world.World',
    'net.minecraft.world.level.LevelReader': 'net.minecraft.world.World',
    'net.minecraft.world.level.chunk.LevelChunk': 'net.minecraft.world.chunk.Chunk',
    'net.minecraft.world.level.chunk.ChunkAccess': 'net.minecraft.world.chunk.Chunk',
    'net.minecraft.world.item.Items': 'net.minecraft.init.Items',
    'net.minecraft.world.level.block.Blocks': 'net.minecraft.init.Blocks',
    'net.minecraft.world.phys.HitResult': 'net.minecraft.util.MovingObjectPosition',
    'net.minecraft.world.phys.BlockHitResult': 'net.minecraft.util.MovingObjectPosition',
    'net.minecraft.world.phys.EntityHitResult': 'net.minecraft.util.MovingObjectPosition',
}

# package wildcard imports
WILDCARDS = {
    'net.minecraft.network.chat': f'{M}.network.chat',
}

# whole-word type renames applied to the code
TYPES = {
    'Identifier': 'ResourceLocation',
    'GuiGraphicsExtractor': 'GuiGraphics',
    'RegistryFriendlyByteBuf': 'FriendlyByteBuf',
    'CompoundTag': 'NBTTagCompound',
    'ListTag': 'NBTTagList',
    'StringTag': 'NBTTagString',
    'ServerPlayer': 'EntityPlayerMP',
    'LocalPlayer': 'EntityClientPlayerMP',
    'ClientLevel': 'WorldClient',
    'ChatScreen': 'GuiChat',
    'ServerLevel': 'WorldServer',
    'LivingEntity': 'EntityLivingBase',
    'LevelAccessor': 'World',
    'LevelReader': 'World',
    'LevelChunk': 'Chunk',
    'ChunkAccess': 'Chunk',
    'HitResult': 'MovingObjectPosition',
    'BlockHitResult': 'MovingObjectPosition',
    'EntityHitResult': 'MovingObjectPosition',
    'Matrix3x2fStack': 'GuiGraphics.Pose',
}

# static members of modern Identifier that live in Identifiers here
IDENTIFIER_STATICS = ['parse', 'tryParse', 'fromNamespaceAndPath', 'withDefaultNamespace', 'tryBuild', 'CODEC',
                      'STREAM_CODEC', 'read', 'isValidNamespace', 'isValidPath']


def add_import(text, name):
    if f'import {name};' in text:
        return text
    return re.sub(r'^(package [\w.]+;\n)', r'\1\nimport ' + name + ';', text, count=1, flags=re.M)


# Shim classes added by this port: imported when their simple name is used and no import of it exists.
SHIMS = {
    'Identifiers': f'{M}.resources.Identifiers',
    'NameAndId': f'{M}.server.players.NameAndId',
    'CommandSourceStack': f'{M}.commands.CommandSourceStack',
    'NbtStrings': f'{M}.nbt.NbtStrings',
    'ServerCompat': f'{M}.server.ServerCompat',
    'StatCollector': 'net.minecraft.util.StatCollector',
}


def ensure_shim_imports(text):
    for simple, fqcn in SHIMS.items():
        if re.search(r'(?<![\w.])' + simple + r'(?:\.|::)', text) and not re.search(r'^import [\w.]+\.' + simple + ';', text, re.M):
            pkg = re.search(r'^package ([\w.]+);', text, re.M)
            if pkg and fqcn.rsplit('.', 1)[0] == pkg.group(1):
                continue
            text = add_import(text, fqcn)
    return text


def port(text):
    used_identifiers = False
    out_lines = []
    for line in text.split('\n'):
        m = re.match(r'^import (static )?([\w.]+?)(\.\*)?;$', line)
        if m and not m.group(1) and m.group(3) and m.group(2) in WILDCARDS:
            line = f'import {WILDCARDS[m.group(2)]}.*;'
        elif m and not m.group(1):
            name = m.group(2)
            if name.startswith('org.jspecify'):
                out_lines.append(line)
                continue
            if name in IMPORTS:
                rep = IMPORTS[name]
                if rep is None:
                    continue
                line = f'import {rep};'
        out_lines.append(line)
    text = '\n'.join(out_lines)

    for s in IDENTIFIER_STATICS:
        if re.search(r'\bIdentifier\.' + s + r'\b', text):
            used_identifiers = True
        text = re.sub(r'\bIdentifier\.' + s + r'\b', 'Identifiers.' + s, text)
    for old, new in TYPES.items():
        text = re.sub(r'(?<![\w.])' + old + r'\b', new, text)
    text = text.replace('Minecraft.getInstance()', 'Minecraft.getMinecraft()')
    text = text.replace('LoggerFactory.getLogger(', 'LogManager.getLogger(')
    # Minecraft client members, only after an obvious Minecraft receiver
    recv = r'((?:Minecraft\.getMinecraft\(\)|\bmc|\bminecraft|\bgetMinecraft\(\)|(?<![\w.])client))'
    for old, new in [('player', 'thePlayer'), ('level', 'theWorld'), ('screen', 'currentScreen'), ('font', 'fontRenderer'),
                     ('options', 'gameSettings'), ('gui', 'ingameGUI'), ('hitResult', 'objectMouseOver'),
                     ('gameRenderer', 'entityRenderer'), ('levelRenderer', 'renderGlobal'), ('gameMode', 'playerController')]:
        text = re.sub(recv + r'\.' + old + r'\b(?!\()', r'\1.' + new, text)
    for old, new in [('setScreen', 'displayGuiScreen'), ('getConnection', 'getNetHandler'), ('isPaused', 'isGamePaused'),
                     ('getSingleplayerServer', 'getIntegratedServer'), ('hasSingleplayerServer', 'isSingleplayer'),
                     ('getSoundManager', 'getSoundHandler')]:
        text = re.sub(recv + r'\.' + old + r'\(', r'\1.' + new + '(', text)
    text = re.sub(recv + r'\.getCameraEntity\(\)', r'\1.renderViewEntity', text)
    text = text.replace('.getRenderViewEntity()', '.renderViewEntity')
    text = text.replace('.gameSettings.keyInventory', '.gameSettings.keyBindInventory')
    text = text.replace('.thePlayer.closeContainer()', '.thePlayer.closeScreen()')
    if 'Minecraft.getMinecraft().getWindow()' in text:
        text = text.replace('Minecraft.getMinecraft().getWindow()', 'Window.get()')
        text = add_import(text, M + '.client.Window')
    # ResourceLocation: the namespace getter name is unambiguous; getPath() is fixed by hand (File and URI have one).
    text = text.replace('.getNamespace()', '.getResourceDomain()')
    # ResourceLocation path on receivers that are plainly ids (File and URI have a getPath() too)
    text = re.sub(r'(\b(?:id|\w+Id|key|location|loc|rl|identifier))\.getPath\(\)', r'\1.getResourcePath()', text)
    text = re.sub(r'\.identifier\(\)\.getPath\(\)', '.identifier().getResourcePath()', text)
    text = re.sub(r'(?<![\w.])IdentifierException\b', 'IllegalArgumentException', text)
    # GameProfile record accessors (authlib 6) on receivers named like profiles
    text = re.sub(r'(\b\w*[Pp]rofile)\.id\(\)', r'\1.getId()', text)
    text = re.sub(r'(\b\w*[Pp]rofile)\.name\(\)', r'\1.getName()', text)
    # Server-side player calls that 1.7.10 spells differently (helpers in ServerCompat)
    text = re.sub(r'(\b\w*[Pp]layer|\bsp)\.sendSystemMessage\(([^;]*?),\s*(true|false)\);', r'ServerCompat.displayClientMessage(\1, \2, \3);', text)
    text = re.sub(r'(\b\w*[Pp]layer|\bsp)\.sendSystemMessage\(', r'ServerCompat.sendSystemMessage(\1, ', text)
    text = re.sub(r'(\b\w*[Pp]layer|\bsp)\.displayClientMessage\(', r'ServerCompat.displayClientMessage(\1, ', text)
    text = re.sub(r'\b\w+\.level\(\)\.getServer\(\)', 'ServerCompat.server()', text)
    recv_chain = r'(\b\w+(?:\.\w+\(\))*)'
    text = re.sub(recv_chain + r'\.getPlayerList\(\)\.getPlayers\(\)', r'ServerCompat.players(\1)', text)
    text = re.sub(recv_chain + r'\.getPlayerList\(\)\.getPlayer\(', r'ServerCompat.player(\1, ', text)
    text = re.sub(r'[^\n;]*\.getPlayerList\(\)\.sendPlayerPermissionLevel\([^;]*\);\n', '', text)
    text = re.sub(recv_chain + r'\.createCommandSourceStack\(\)', r'CommandSourceStack.of(\1)', text)
    text = re.sub(r'(\b\w+)\.nameAndId\(\)', r'NameAndId.of(\1)', text)
    text = text.replace('Minecraft.getMinecraft().getUser().getProfileId()', 'Minecraft.getMinecraft().getSession().func_148256_e().getId()')
    text = re.sub(r'(\b\w*[Pp]layer|\bsp|\bentity)\.level\(\)', r'\1.worldObj', text)
    # Player and entity getters with modern-only names
    text = text.replace('.getUUID()', '.getUniqueID()')
    text = text.replace('.getGameProfile().name()', '.getGameProfile().getName()')
    text = text.replace('.getGameProfile().id()', '.getGameProfile().getId()')
    text = re.sub(r'import static net\.minecraft\.network\.chat\.CommonComponents\.', 'import static ' + M + '.network.chat.CommonComponents.', text)
    # Modern Player / Level-less entity types used as types (declarations, generics, casts, instanceof)
    text = re.sub(r'(?<![\w.])Player(?=\s+[a-z_]\w*|\s*[>,)\]]|::|\.class)', 'EntityPlayer', text)
    if 'import net.minecraft.client.gui.GuiScreen;' in text:
        text = re.sub(r'(?<![\w.])Screen(?=\s+[a-z_]\w*|\s*[>,)\]]|::|\.class)', 'GuiScreen', text)
    # A modern Level object is a 1.7.10 World; ResourceKey<Level> keeps the Level shim (a dimension key namespace)
    if 'import ' + M + '.world.level.Level;' in text:
        n = text
        text = re.sub(r'(?<![\w.<])Level(?=\s+[a-z_]\w*\s*[,)=;:])', 'World', text)
        text = re.sub(r'\(Level\)', '(World)', text)
        text = re.sub(r'instanceof Level\b', 'instanceof World', text)
        if text != n:
            text = add_import(text, 'net.minecraft.world.World')
    lvl = r'((?<![\w.])(?:\w+\.)*(?:\w*[lL]evel|world|worldObj))'
    text = re.sub(lvl + r'\.dimension\(\)', r'Level.dimension(\1)', text)
    text = re.sub(lvl + r'\.isClientSide\(\)', r'\1.isRemote', text)
    text = re.sub(r'(\b\w+)\.level\(\)\.isClientSide\(\)', r'\1.worldObj.isRemote', text)
    text = re.sub(r'(\b\w+)\.blockPosition\(\)', r'BlockPos.of(\1)', text)
    text = re.sub(r'(\b\w+)\.getItemInHand\(([^()]*)\)', r'InteractionHand.itemInHand(\1, \2)', text)
    # entity positions (modern Vec3 from 1.7.10 entities)
    text = re.sub(r'((?<![\w.])\w+(?:\.\w+(?:\(\))?)*)\.position\(\)', r'Vec3.position(\1)', text)
    text = re.sub(r'(\b\w+)\.getPosition\((\w+)\)', r'Vec3.position(\1, \2)', text)
    # Tag in generic/variable position (not other words like TagKey)
    text = re.sub(r'(?<![\w.])Tag(?=[ >,)\[])', 'NBTBase', text)

    if 'NBTTagString.quoteAndEscape' in text or 'NBTTagString::quoteAndEscape' in text:
        text = text.replace('NBTTagString.quoteAndEscape', 'NbtStrings.quoteAndEscape')
        text = text.replace('NBTTagString::quoteAndEscape', 'NbtStrings::quoteAndEscape')
        text = add_import(text, f'{M}.nbt.NbtStrings')
    if re.search(r'(?<![\w.])Identifiers\.', text):
        used_identifiers = True
    # GLFW key constants -> LWJGL 2 Keyboard codes
    if 'GLFW.GLFW_KEY_' in text:
        glfw = {'ENTER': 'RETURN', 'KP_ENTER': 'NUMPADENTER', 'KP_SUBTRACT': 'SUBTRACT', 'KP_ADD': 'ADD',
                'KP_MULTIPLY': 'MULTIPLY', 'KP_DIVIDE': 'DIVIDE', 'BACKSPACE': 'BACK', 'PAGE_UP': 'PRIOR',
                'PAGE_DOWN': 'NEXT', 'LEFT_SHIFT': 'LSHIFT', 'RIGHT_SHIFT': 'RSHIFT', 'LEFT_CONTROL': 'LCONTROL',
                'RIGHT_CONTROL': 'RCONTROL', 'LEFT_ALT': 'LMENU', 'RIGHT_ALT': 'RMENU', 'LEFT_SUPER': 'LMETA',
                'RIGHT_SUPER': 'RMETA', 'CAPS_LOCK': 'CAPITAL', 'LEFT_BRACKET': 'LBRACKET',
                'RIGHT_BRACKET': 'RBRACKET', 'GRAVE_ACCENT': 'GRAVE', 'EQUAL': 'EQUALS'}
        text = re.sub(r'GLFW\.GLFW_KEY_KP_(\d)', r'Keyboard.KEY_NUMPAD\1', text)
        text = re.sub(r'GLFW\.GLFW_KEY_(\w+)', lambda m: 'Keyboard.KEY_' + glfw.get(m.group(1), m.group(1)), text)
        text = text.replace('import org.lwjgl.glfw.GLFW;', 'import org.lwjgl.input.Keyboard;')
        if 'GLFW.' not in text:
            pass
        text = add_import(text, 'org.lwjgl.input.Keyboard')
    # NBTTagCompound setters with modern names (getters differ in shape and are ported by hand)
    for old, new in [('putInt', 'setInteger'), ('putString', 'setString'), ('putBoolean', 'setBoolean'),
                     ('putLong', 'setLong'), ('putDouble', 'setDouble'), ('putFloat', 'setFloat'),
                     ('putShort', 'setShort'), ('putIntArray', 'setIntArray'), ('putByteArray', 'setByteArray')]:
        # only on receivers that are plainly NBT compounds (the config serializer has put* methods too)
        text = re.sub(r'(\b(?:nbt|tag|compound|root|\w*Tag|\w*Nbt|\w*NBT))\.' + old + r'\(', r'\1.' + new + '(', text)
    # Render pipelines are a modern GPU concept: drop them from GuiGraphics calls
    text = re.sub(r'(\.(?:fill|blit|blitSprite|fillGradient)\()RenderPipelines\.\w+,\s*', r'\1', text)
    text = text.replace('import net.minecraft.client.renderer.RenderPipelines;\n', '')
    # client I18n: modern get/exists -> 1.7.10 format / StatCollector
    text = re.sub(r'(?<![\w.])I18n\.get\(', 'I18n.format(', text)
    text = re.sub(r'(?<![\w.])I18n\.exists\(', 'StatCollector.canTranslate(', text)
    text = ensure_shim_imports(text)
    # duplicate imports (the script may add one that a later rule also maps to)
    seen = set()
    out = []
    for line in text.split('\n'):
        if line.startswith('import '):
            if line in seen:
                continue
            seen.add(line)
        out.append(line)
    return '\n'.join(out)


for path in sys.argv[1:]:
    with open(path, encoding='utf-8') as f:
        src = f.read()
    new = port(src)
    if new != src:
        with open(path, 'w', encoding='utf-8') as f:
            f.write(new)
        print('ported', path)
