package com.motioncraft.client;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.motioncraft.MotionCraft;
import com.motioncraft.client.config.MotionConfigScreen;
import com.motioncraft.client.command.MotionCommands;
import com.motioncraft.client.emote.EmoteWheelScreen;
import com.motioncraft.client.motion.ContainerBlocks;
import com.motioncraft.client.motion.MotionDebugSnapshot;
import com.motioncraft.client.motion.PlayerMotion;
import com.motioncraft.client.motion.ToolResolver;
import com.motioncraft.client.render.FirstPersonPose;
import com.motioncraft.client.render.MotionDebugHud;
import com.motioncraft.config.CustomAnimations;
import com.motioncraft.config.MotionConfig;
import com.motioncraft.config.MotionConfigIO;
import com.motioncraft.engine.AnimationClip;
import com.motioncraft.engine.Emote;
import com.motioncraft.engine.MotionAction;
import com.motioncraft.engine.MotionCategory;
import com.motioncraft.engine.MotionClipRegistry;
import com.motioncraft.engine.MotionClips;
import com.motioncraft.engine.MotionSettings;
import com.motioncraft.engine.ToolKind;
import com.motioncraft.network.EmotePayload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerEarsModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class MotionCraftClient implements ClientModInitializer {
	private static final long EMOTE_COOLDOWN_MILLIS = 450L;
	private static final long EMOTE_SELECTION_GRACE_MILLIS = 250L;

	private static MotionCraftClient instance;

	private final Map<UUID, PlayerMotion> motions = new HashMap<>();

	private MotionConfig config;
	private MotionSettings settings;
	private Path configPath;
	private Path animationsPath;
	private KeyMapping openConfigKey;
	private KeyMapping emoteKey;
	private KeyMapping debugKey;
	private long emoteCooldownUntil;
	private long emoteSelectionGraceUntil;
	private boolean debugHud;
	private boolean suppressEmoteUntilRelease;

	@Override
	public void onInitializeClient() {
		instance = this;
		configPath = FabricLoader.getInstance().getConfigDir().resolve("motioncraft.json");
		animationsPath = FabricLoader.getInstance().getConfigDir()
				.resolve("motioncraft")
				.resolve("animations");
		MotionClipRegistry registry = MotionClipRegistry.shared();
		registry.clear();
		int custom = CustomAnimations.load(animationsPath, registry);
		config = MotionConfigIO.loadOrCreate(configPath);
		settings = config.toSettings();

		KeyMapping.Category category = KeyMapping.Category.register(MotionCraft.id("main"));

		openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.motioncraft.open_config",
				InputConstants.KEY_M,
				category));

		emoteKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.motioncraft.emote",
				InputConstants.KEY_G,
				category));

		debugKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.motioncraft.debug",
				InputConstants.KEY_F9,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
		registerInteractionEvents();
		MotionDebugHud.register();
		MotionCommands.register();

		ClientPlayNetworking.registerGlobalReceiver(EmotePayload.TYPE, (payload, context) ->
				context.client().execute(() -> applyRemoteEmote(payload)));

		MotionCraft.LOGGER.info("MotionCraft listo: {} animaciones contextuales ({} personalizadas)",
				registry.resolve().size(), custom);
	}

	private void registerInteractionEvents() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			recordInteraction(player, level, classifyAttack(player), 6);
			return InteractionResult.PASS;
		});

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (level.isClientSide()) {
				MotionAction action = classifyUse(stack, player, true);
				if (action == MotionAction.INTERACT
						&& ContainerBlocks.isContainer(level.getBlockState(hitResult.getBlockPos()))) {
					action = MotionAction.OPEN_CONTAINER;
				}
				recordInteraction(player, level, action, actionTicks(action));
			}
			return InteractionResult.PASS;
		});

		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (level.isClientSide()) {
				MotionAction action = classifyUse(stack, player, false);
				recordInteraction(player, level, action, actionTicks(action));
			}
			return InteractionResult.PASS;
		});
	}

	private static MotionAction classifyAttack(Player player) {
		ToolKind tool = ToolResolver.resolve(player.getMainHandItem());
		if (tool == ToolKind.MACE) {
			return MotionAction.MACE_SMASH;
		}
		if (tool == ToolKind.SPEAR) {
			return MotionAction.SPEAR_THRUST;
		}
		Vec3 velocity = player.getDeltaMovement();
		double horizontal = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);

		if (!player.onGround() && !player.isInWater() && velocity.y < -0.05
				&& player.fallDistance > 0.0f) {
			return MotionAction.ATTACK_CRIT;
		}

		if (tool == ToolKind.SWORD && player.onGround() && !player.isSprinting() && horizontal > 0.05) {
			return MotionAction.ATTACK_SWEEP;
		}
		return MotionAction.ATTACK;
	}

	private static MotionAction classifyUse(ItemStack stack, Player player, boolean onBlock) {
		if (stack.isEmpty()) {
			return onBlock ? MotionAction.INTERACT : MotionAction.NONE;
		}

		if (stack.getItem() instanceof BucketItem || stack.getItem() instanceof SolidBucketItem) {
			return MotionAction.BUCKET;
		}
		if (stack.getItem() instanceof SnowballItem || stack.getItem() instanceof EggItem
				|| stack.getItem() instanceof EnderpearlItem
				|| stack.getItem() instanceof ExperienceBottleItem) {
			return MotionAction.THROW;
		}
		if (stack.getItem() instanceof FireworkRocketItem) {
			return MotionAction.FIREWORK;
		}
		if (stack.getItem() instanceof LeadItem) {
			return MotionAction.LEASH;
		}
		if (stack.getItem() == Items.FISHING_ROD) {
			return player.fishing != null ? MotionAction.FISHING_REEL : MotionAction.FISHING_CAST;
		}

		if (stack.getUseAnimation() != ItemUseAnimation.NONE) {
			return MotionAction.NONE;
		}

		if (onBlock) {
			return ToolResolver.isBlockItem(stack) ? MotionAction.PLACE : MotionAction.INTERACT;
		}

		return MotionAction.NONE;
	}

	private static int actionTicks(MotionAction action) {
		return switch (action) {
			case FISHING_REEL -> 20;
			case FISHING_CAST -> 10;
			case THROW, BUCKET, FIREWORK, LEASH -> 8;
			default -> 6;
		};
	}

	private void recordInteraction(Player player, Level level, MotionAction action, int ticks) {
		if (action == MotionAction.NONE || !level.isClientSide()) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		if (client.player != player) {
			return;
		}
		PlayerMotion motion = motions.computeIfAbsent(player.getUUID(), id -> new PlayerMotion());
		motion.recordAction(action, ticks);
	}

	public static MotionCraftClient get() {
		return instance;
	}

	public boolean playClip(String id) {
		boolean played = false;
		for (PlayerMotion motion : motions.values()) {
			played |= motion.playClip(id, settings);
		}
		return played;
	}

	public int reloadAnimations() {
		MotionClipRegistry registry = MotionClipRegistry.shared();
		registry.clear();
		int custom = CustomAnimations.load(animationsPath, registry);
		Map<String, AnimationClip> clips = registry.resolve();
		for (PlayerMotion motion : motions.values()) {
			motion.reloadClips(clips);
		}
		config.normalize();
		settings = config.toSettings();
		return custom;
	}

	public MotionConfig config() {
		return config;
	}

	public void saveConfig() {
		config.normalize();
		settings = config.toSettings();
		try {
			MotionConfigIO.save(configPath, config);
		} catch (IOException exception) {
			MotionCraft.LOGGER.error("No se pudo guardar la configuración de MotionCraft", exception);
		}
	}

	public void resetConfig() {
		config = MotionConfig.defaults();
		saveConfig();
	}

	public boolean capeEnabled() {
		MotionSettings current = settings;
		return current != null && current.active(MotionClips.CAPE, MotionCategory.MOVEMENT);
	}

	public void applyPose(Player player, PlayerModel model, float walkPhase, float gaitAmount) {
		MotionSettings current = settings;
		if (!current.enabled()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		if (client.player == null || player.level() == null) {
			return;
		}

		boolean local = player == client.player;
		double distanceSq = local ? 0.0 : player.distanceToSqr(client.player);
		double maxDistance = current.maxDistance();
		if (!local && distanceSq > maxDistance * maxDistance) {
			motions.remove(player.getUUID());
			return;
		}

		double lodDistance = maxDistance * 0.6;
		boolean lod = !local && current.lod() && distanceSq > lodDistance * lodDistance;

		PlayerMotion motion = motions.computeIfAbsent(player.getUUID(), id -> new PlayerMotion());
		if (model instanceof PlayerCapeModel || model instanceof PlayerEarsModel) {
			motion.applyCached(model);
		} else {
			motion.updateAndApply(player, model, current, lod, walkPhase, gaitAmount);
		}
	}

	private void onEndClientTick(Minecraft client) {
		while (openConfigKey.consumeClick()) {
			if (client.gui.screen() == null) {
				client.gui.setScreen(new MotionConfigScreen(null));
			}
		}

		if (suppressEmoteUntilRelease && !emoteKey.isDown()) {
			suppressEmoteUntilRelease = false;
		}
		boolean openWheel = false;
		while (emoteKey.consumeClick()) {
			if (!suppressEmoteUntilRelease) {
				openWheel = true;
			}
		}
		while (debugKey.consumeClick()) {
			debugHud = !debugHud;
		}
		if (openWheel) {
			openEmoteWheel(client);
		}

		if (client.level == null) {
			motions.clear();
			return;
		}

		if (client.player != null) {
			PlayerMotion motion = motions.get(client.player.getUUID());
			if (motion != null && motion.emotePlaying() && shouldCancelEmote(client)) {
				cancelEmote(client, motion);
			}
		}

		if (client.level.getGameTime() % 200L == 0L) {
			motions.keySet().removeIf(uuid -> client.level.getEntity(uuid) == null);
		}
	}

	public void onEmoteWheelClosed() {
		suppressEmoteUntilRelease = emoteKey != null && emoteKey.isDown();
	}

	private void openEmoteWheel(Minecraft client) {
		if (client.player == null || client.gui.screen() != null) {
			return;
		}
		PlayerMotion motion = motions.get(client.player.getUUID());
		if (motion != null && motion.emotePlaying()) {
			cancelEmote(client, motion);
		}

		client.gui.setScreen(new EmoteWheelScreen(emoteKey));
	}

	public boolean playEmote(Emote emote) {
		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null || emote == null || emote == Emote.NONE) {
			return false;
		}
		long now = System.currentTimeMillis();
		if (now < emoteCooldownUntil) {
			return false;
		}
		emoteCooldownUntil = now + EMOTE_COOLDOWN_MILLIS;
		emoteSelectionGraceUntil = now + EMOTE_SELECTION_GRACE_MILLIS;

		PlayerMotion motion = motions.computeIfAbsent(player.getUUID(), id -> new PlayerMotion());
		motion.recordEmote(emote, 6);

		if (ClientPlayNetworking.canSend(EmotePayload.TYPE)) {
			ClientPlayNetworking.send(new EmotePayload(player.getUUID(), emote));
		}
		return true;
	}

	public List<Emote> wheelEmotes() {
		return config.wheelEmotes();
	}

	public boolean debugHudEnabled() {
		return debugHud;
	}

	public MotionDebugSnapshot debugSnapshot() {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null) {
			return null;
		}
		PlayerMotion motion = motions.get(client.player.getUUID());
		return motion == null ? null : motion.snapshot();
	}

	public void applyFirstPersonPose(PoseStack poseStack, int entityId, float walkPhase, float gaitAmount) {
		MotionSettings current = settings;
		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (current == null || !current.enabled() || !config.firstPerson || player == null
				|| player.getId() != entityId) {
			return;
		}
		PlayerMotion motion = motions.computeIfAbsent(player.getUUID(), id -> new PlayerMotion());
		motion.update(player, current, false, walkPhase, gaitAmount);
		FirstPersonPose.apply(poseStack, motion.pose());
	}

	private void cancelEmote(Minecraft client, PlayerMotion motion) {
		if (!motion.cancelEmote()) {
			return;
		}
		Player player = client.player;
		if (player != null && ClientPlayNetworking.canSend(EmotePayload.TYPE)) {
			ClientPlayNetworking.send(new EmotePayload(player.getUUID(), Emote.NONE));
		}
	}

	private boolean shouldCancelEmote(Minecraft client) {
		if (System.currentTimeMillis() < emoteSelectionGraceUntil) {
			return false;
		}
		if (client.gui.screen() != null) {
			return true;
		}
		if (client.player != null && client.player.hurtTime > 0) {
			return true;
		}
		var options = client.options;
		return options.keyUp.isDown()
				|| options.keyDown.isDown()
				|| options.keyLeft.isDown()
				|| options.keyRight.isDown()
				|| options.keyJump.isDown()
				|| options.keyShift.isDown()
				|| options.keySprint.isDown()
				|| options.keyAttack.isDown()
				|| options.keyUse.isDown()
				|| options.keyDrop.isDown();
	}

	private void applyRemoteEmote(EmotePayload payload) {
		if (payload.protocol() != EmotePayload.PROTOCOL_VERSION) {
			return;
		}
		Minecraft client = Minecraft.getInstance();
		if (client.level == null) {
			return;
		}
		Entity entity = client.level.getEntity(payload.player());
		if (!(entity instanceof Player player) || player == client.player) {
			return;
		}
		PlayerMotion motion = motions.computeIfAbsent(player.getUUID(), id -> new PlayerMotion());
		if (payload.emote() == Emote.NONE) {
			motion.cancelEmote();
		} else {
			motion.recordEmote(payload.emote(), 8);
		}
	}
}
