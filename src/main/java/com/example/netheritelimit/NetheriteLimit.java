package com.example.netheritelimit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Only ONE of each netherite armor piece / tool can be crafted (smithing table) per server.
 * What has been crafted is saved in <world folder>/netherite_limit.txt
 */
public class NetheriteLimit implements ModInitializer {

	public static final Set<String> LIMITED = Set.of(
			"minecraft:netherite_helmet",
			"minecraft:netherite_chestplate",
			"minecraft:netherite_leggings",
			"minecraft:netherite_boots",
			"minecraft:netherite_sword",
			"minecraft:netherite_axe",
			"minecraft:netherite_pickaxe",
			"minecraft:netherite_shovel",
			"minecraft:netherite_hoe");

	private static final Set<String> CRAFTED = Collections.synchronizedSet(new HashSet<>());
	private static volatile Path saveFile = null;

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(NetheriteLimit::load);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			CRAFTED.clear();
			saveFile = null;
		});
	}

	private static void load(MinecraftServer server) {
		CRAFTED.clear();
		saveFile = server.getWorldPath(LevelResource.ROOT).resolve("netherite_limit.txt");
		try {
			if (Files.exists(saveFile)) {
				for (String line : Files.readAllLines(saveFile, StandardCharsets.UTF_8)) {
					line = line.trim();
					if (!line.isEmpty()) CRAFTED.add(line);
				}
			}
		} catch (IOException e) {
			System.err.println("[netherite-limit] Could not read " + saveFile + ": " + e);
		}
	}

	public static String idOf(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
	}

	public static boolean isBlocked(ItemStack stack) {
		if (stack.isEmpty()) return false;
		String id = idOf(stack);
		return LIMITED.contains(id) && CRAFTED.contains(id);
	}

	public static void markCrafted(ItemStack stack) {
		if (stack.isEmpty()) return;
		String id = idOf(stack);
		if (!LIMITED.contains(id)) return;
		if (CRAFTED.add(id)) save();
	}

	private static void save() {
		Path file = saveFile;
		if (file == null) return;
		try {
			List<String> lines;
			synchronized (CRAFTED) {
				lines = CRAFTED.stream().sorted().toList();
			}
			Files.write(file, lines, StandardCharsets.UTF_8);
		} catch (IOException e) {
			System.err.println("[netherite-limit] Could not write " + file + ": " + e);
		}
	}
}
