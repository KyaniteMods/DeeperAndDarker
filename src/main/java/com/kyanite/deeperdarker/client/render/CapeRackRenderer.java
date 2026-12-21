package com.kyanite.deeperdarker.client.render;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.client.DDModelLayers;
import com.kyanite.deeperdarker.content.CapeRackType;
import com.kyanite.deeperdarker.content.blocks.CapeRackBlock;
import com.kyanite.deeperdarker.content.entities.blocks.CapeRackBlockEntity;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CapeRackRenderer implements BlockEntityRenderer<CapeRackBlockEntity> {
    public static final ResourceLocation DEFAULT_RACK_TEXTURE = DeeperDarker.id("textures/entity/cape_rack/wooden.png");
    public static final ResourceLocation DEFAULT_CAPE_TEXTURE = DeeperDarker.id("textures/entity/cape_rack/cape/default.png");

    public static final String RACK = "rack";
    private final ModelPart rack;
    private final ModelPart cape;

    public CapeRackRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart rackModel = context.bakeLayer(DDModelLayers.CAPE_RACK);
        rack = rackModel.getChild(RACK);
        ModelPart playerModel = context.bakeLayer(DDModelLayers.CAPE_RACK_PLAYER);
        cape = playerModel.getChild("cloak");
    }

    public static LayerDefinition createModel() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition rack = partdefinition.addOrReplaceChild("rack", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -15.0F, 5.0F, 16.0F, 3.0F, 3.0F, CubeDeformation.NONE)
                .texOffs(0, 6).addBox(-8.0F, -18.0F, 5.0F, 16.0F, 3.0F, 3.0F, CubeDeformation.NONE), PartPose.offset(0.0F, 24.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void render(CapeRackBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource multiBufferSource, int light, int overlay) {
        RenderType capeRenderType = getCapeRenderType(blockEntity.getOwnerProfile());
        Direction direction = blockEntity.getBlockState().getValue(CapeRackBlock.FACING);

        long gameTime = blockEntity.getLevel() != null ? blockEntity.getLevel().getGameTime() : 0L;

        if (Minecraft.getInstance().level != null) {
            HolderLookup.RegistryLookup<CapeRackType> lookup = Minecraft.getInstance().level.registryAccess().lookupOrThrow(CapeRackType.RESOURCE_KEY);
            RenderType rackRenderType = getRackRenderType(blockEntity.getRackType(lookup));

            poseStack.pushPose();
            poseStack.translate(0.5f, 0.0f, 0.5f);
            poseStack.mulPose(Axis.YN.rotationDegrees(direction.getOpposite().toYRot()));
            poseStack.translate(-0.5f, 0.0f, -0.5f);
            poseStack.translate(0.5f, 1.5f, 0.5f);
            poseStack.scale(-0.999f, -1.0f, 0.999f);
            rack.render(poseStack, multiBufferSource.getBuffer(rackRenderType), light, overlay);
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.0f, 0.5f);
        poseStack.mulPose(Axis.YN.rotationDegrees(direction.getOpposite().toYRot()));
        poseStack.translate(-0.5f, 0.0f, -0.5f);
        poseStack.translate(0.5f, 0.0f, 13.0f / 16.0f);
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(capeRenderType);
        float state = getRotationState(blockEntity.getBlockPos(), partialTicks, gameTime);
        cape.xRot = (-0.0125f + 0.01f * Mth.cos(Mth.PI * 2.0f * state)) * Mth.PI;
        cape.y = -15.0f;
        cape.render(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public static float getRotationState(BlockPos pos, float partialTicks, long gameTime) {
        return ((float)Math.floorMod(pos.getX() * 7 + pos.getY() * 9 + pos.getZ() * 13 + gameTime, 100L) + partialTicks) / 100.0f;
    }

    public static RenderType getCapeRenderType(@Nullable GameProfile gameProfile) {
        if (gameProfile != null) {
            SkinManager skinManager = Minecraft.getInstance().getSkinManager();
            Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> map = skinManager.getInsecureSkinInformation(gameProfile);
            if (map.containsKey(MinecraftProfileTexture.Type.CAPE)) {
                return RenderType.entityTranslucent(skinManager.registerTexture(map.get(MinecraftProfileTexture.Type.CAPE), MinecraftProfileTexture.Type.CAPE));
            }
        }
        return RenderType.entityCutoutNoCullZOffset(DEFAULT_CAPE_TEXTURE);
    }

    public static RenderType getRackRenderType(@Nullable Holder<CapeRackType> type) {
        if (type == null) {
            return RenderType.entityTranslucent(DEFAULT_RACK_TEXTURE);
        }
        return RenderType.entityTranslucent(type.value().texture().withPrefix("textures/").withSuffix(".png"));
    }
}
