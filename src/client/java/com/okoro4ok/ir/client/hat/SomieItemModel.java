package com.okoro4ok.ir.client.hat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.GeometryUtils;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Renders the Somie mini-doll hat directly from the geometry and display transforms of {@code ir:item/somie},
 * dynamically textured with the wearing/holding player's live skin (or the local player's skin in GUI).
 */
public final class SomieItemModel implements ItemModel {
	private final SomieSpecialRenderer specialRenderer;
	private final ModelRenderProperties properties;
	private final PlayerSkinRenderCache playerSkinRenderCache;
	private final Supplier<Vector3fc[]> extents;
	private final Matrix4fc transformation;

	private SomieItemModel(
		final SomieSpecialRenderer specialRenderer,
		final ModelRenderProperties properties,
		final PlayerSkinRenderCache playerSkinRenderCache,
		final Vector3fc[] extents,
		final Matrix4fc transformation
	) {
		this.specialRenderer = specialRenderer;
		this.properties = properties;
		this.playerSkinRenderCache = playerSkinRenderCache;
		this.extents = () -> extents;
		this.transformation = transformation;
	}

	@Override
	public void update(
		final ItemStackRenderState output,
		final ItemStack item,
		final ItemModelResolver resolver,
		final ItemDisplayContext displayContext,
		final @Nullable ClientLevel level,
		final @Nullable ItemOwner owner,
		final int seed
	) {
		output.appendModelIdentityElement(this);
		ItemStackRenderState.LayerRenderState layer = output.newLayer();
		if (item.hasFoil()) {
			ItemStackRenderState.FoilType foilType = ItemStackRenderState.FoilType.STANDARD;
			layer.setFoilType(foilType);
			output.setAnimated();
			output.appendModelIdentityElement(foilType);
		}

		Identifier skinTexture = this.resolveSkinTexture(item, owner);
		layer.setExtents(this.extents);
		layer.setLocalTransform(this.transformation);
		layer.setupSpecialModel(this.specialRenderer, skinTexture);
		output.appendModelIdentityElement(skinTexture);
		this.properties.applyToLayer(layer, displayContext);
	}

	private Identifier resolveSkinTexture(final ItemStack item, final @Nullable ItemOwner owner) {
		ResolvableProfile profile = item.get(DataComponents.PROFILE);
		if (profile != null) {
			return this.playerSkinRenderCache.getOrDefault(profile).playerSkin().body().texturePath();
		}
		if (owner != null && owner.asLivingEntity() instanceof AbstractClientPlayer player) {
			return player.getSkin().body().texturePath();
		}
		AbstractClientPlayer localPlayer = Minecraft.getInstance().player;
		if (localPlayer != null) {
			return localPlayer.getSkin().body().texturePath();
		}
		return DefaultPlayerSkin.getDefaultSkin().body().texturePath();
	}

	private record BakedDollQuad(Vector3fc[] positions, float[] us, float[] vs, Vector3fc normal) {
	}

	private static final class SomieSpecialRenderer implements SpecialModelRenderer<Identifier> {
		private final List<BakedDollQuad> quads;
		private final Vector3fc[] extents;

		private SomieSpecialRenderer(final List<BakedDollQuad> quads, final Vector3fc[] extents) {
			this.quads = quads;
			this.extents = extents;
		}

		@Override
		public void submit(
			final @Nullable Identifier skinTexture,
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final int overlayCoords,
			final boolean hasFoil,
			final int outlineColor
		) {
			Identifier texture = skinTexture != null ? skinTexture : DefaultPlayerSkin.getDefaultSkin().body().texturePath();
			RenderType renderType = RenderTypes.entityTranslucent(texture);
			submitNodeCollector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
				Matrix4f poseMatrix = pose.pose();
				Vector3f pos = new Vector3f();
				Vector3f normal = new Vector3f();
				for (BakedDollQuad quad : this.quads) {
					pose.transformNormal(quad.normal(), normal);
					for (int i = 0; i < 4; i++) {
						poseMatrix.transformPosition(quad.positions()[i], pos);
						buffer.addVertex(
							pos.x(),
							pos.y(),
							pos.z(),
							-1,
							quad.us()[i],
							quad.vs()[i],
							overlayCoords,
							lightCoords,
							normal.x(),
							normal.y(),
							normal.z()
						);
					}
				}
			});
		}

		@Override
		public void getExtents(final Consumer<Vector3fc> output) {
			for (Vector3fc extent : this.extents) {
				output.accept(extent);
			}
		}

		@Override
		public @Nullable Identifier extractArgument(final ItemStack stack) {
			return null;
		}
	}

	public record Unbaked(Identifier base, Optional<Transformation> transformation) implements ItemModel.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(
					Identifier.CODEC.fieldOf("base").forGetter(Unbaked::base),
					Transformation.EXTENDED_CODEC.optionalFieldOf("transformation").forGetter(Unbaked::transformation)
				)
				.apply(i, Unbaked::new)
		);

		@Override
		public void resolveDependencies(final ResolvableModel.Resolver resolver) {
			resolver.markDependency(this.base);
		}

		@Override
		public ItemModel bake(final ItemModel.BakingContext context, final Matrix4fc transformation) {
			Matrix4fc modelTransform = Transformation.compose(transformation, this.transformation);
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel resolvedModel = baker.getModel(this.base);
			TextureSlots textureSlots = resolvedModel.getTopTextureSlots();
			ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedModel, textureSlots);

			List<BakedDollQuad> quads = new ArrayList<>();
			List<Vector3fc> extentsList = new ArrayList<>();
			UnbakedGeometry geometry = resolvedModel.getTopGeometry();
			if (geometry instanceof UnbakedCuboidGeometry cuboidGeometry) {
				for (CuboidModelElement element : cuboidGeometry.elements()) {
					bakeElement(element, quads, extentsList);
				}
			}

			Vector3fc[] extents = extentsList.toArray(Vector3fc[]::new);
			SomieSpecialRenderer renderer = new SomieSpecialRenderer(List.copyOf(quads), extents);
			return new SomieItemModel(renderer, properties, context.playerSkinRenderCache(), extents, modelTransform);
		}

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		private static void bakeElement(
			final CuboidModelElement element,
			final List<BakedDollQuad> outQuads,
			final List<Vector3fc> outExtents
		) {
			Vector3fc from = element.from();
			Vector3fc to = element.to();
			CuboidRotation rotation = element.rotation();
			for (Map.Entry<Direction, CuboidFace> entry : element.faces().entrySet()) {
				Direction facing = entry.getKey();
				CuboidFace face = entry.getValue();
				CuboidFace.UVs uvs = face.uvs();
				if (uvs == null) {
					continue;
				}
				FaceInfo faceInfo = FaceInfo.fromFacing(facing);
				Vector3fc[] positions = new Vector3fc[4];
				float[] us = new float[4];
				float[] vs = new float[4];
				for (int i = 0; i < 4; i++) {
					Vector3f vertex = faceInfo.getVertexInfo(i).select(from, to).div(16.0F);
					if (rotation != null) {
						vertex.sub(rotation.origin());
						rotation.transform().transformPosition(vertex);
						vertex.add(rotation.origin());
					}
					positions[i] = vertex;
					outExtents.add(vertex);
					us[i] = CuboidFace.getU(uvs, face.rotation(), i);
					vs[i] = CuboidFace.getV(uvs, face.rotation(), i);
				}
				Vector3f normal = new Vector3f();
				GeometryUtils.normal(positions[0], positions[1], positions[2], normal);
				if (!normal.isFinite() || normal.lengthSquared() < 1.0E-6F) {
					normal.set(facing.getUnitVec3f());
				}
				outQuads.add(new BakedDollQuad(positions, us, vs, normal));
			}
		}
	}
}
