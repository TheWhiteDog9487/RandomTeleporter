package xyz.thewhitedog9487.Event

import com.mojang.brigadier.CommandDispatcher
import net.fabricmc.fabric.api.resource.v1.ResourceLoader
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.ParseBox
import net.minecraft.commands.SuggestionBox
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.PreparableReloadListener
import xyz.thewhitedog9487.CommandRegister
import xyz.thewhitedog9487.CommandRootNodeName
import xyz.thewhitedog9487.ModID

fun ResourceReloaderListenerRegister() {
    ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
        Identifier.fromNamespaceAndPath(
            ModID,
            "translate_text_apply"),
        object: SimpleReloadListener<Unit>() {
            override fun prepare(p0: PreparableReloadListener.SharedState) = Unit

            override fun apply(p0: Unit, p1: PreparableReloadListener.SharedState) {
                if (MinecraftServerInstanceBackendField == null) {
//                    Minecraft客户端正在加载，服务器实例不存在，此时应该注册事件
                    CommandRegister()
                    return }

                val CommandsInstance = MinecraftServerInstance.commands
                val ParseDispatcher = CommandsInstance.parseBox().dispatcher
                val SuggestionDispatcher = CommandsInstance.suggestionBox().dispatcher

                for (RootNode in listOf(ParseDispatcher.root, SuggestionDispatcher.root)) {
                    RootNode.children.removeIf { ChildNode -> ChildNode.name in CommandRootNodeName } }

                // 转换器只接受 CommandSourceStack 的树，所以先在临时树里注册再转换
                val TempDispatcher = CommandDispatcher<CommandSourceStack>()
                CommandRegister(TempDispatcher)
                ParseBox
                    .fromFullTree(TempDispatcher)
                    .dispatcher
                    .root
                    .children
                    .forEach { ParseDispatcher.root.addChild(it) }
                SuggestionBox
                    .fromFullTree(TempDispatcher)
                    .dispatcher
                    .root
                    .children
                    .forEach { SuggestionDispatcher.root.addChild(it) }

                MinecraftServerInstance.playerList.players.forEach { ServerPlayer ->
                    CommandsInstance.sendCommands(ServerPlayer) } } } ) }
