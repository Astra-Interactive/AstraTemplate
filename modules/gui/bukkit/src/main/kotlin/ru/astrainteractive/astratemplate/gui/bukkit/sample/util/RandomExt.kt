package ru.astrainteractive.astratemplate.gui.bukkit.sample.util

import org.bukkit.ChatColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import kotlin.random.Random

internal fun Random.nextChatColor(): ChatColor = ChatColor.entries[nextInt(ChatColor.entries.size)]

internal fun Random.nextItemStacks(count: Int): List<ItemStack> {
    val itemMaterials = Material.entries.filter(Material::isItem)
    return List(count) { ItemStack(itemMaterials.random(this)) }
}
