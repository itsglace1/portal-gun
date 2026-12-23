// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import net.minecraft.world.entity.Entity;

public class PortalGunMovablesModel {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "portal_gun_movables_converted"), "main");
	private final ModelPart core;
	private final ModelPart lever;

	public PortalGunMovablesModel(ModelPart root) {
		this.core = root.getChild("core");
		this.lever = root.getChild("lever");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition core = partdefinition.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 8.0F, 4.0F));

		PartDefinition lever = partdefinition.addOrReplaceChild("lever", CubeListBuilder.create().texOffs(0, 6).addBox(6.6569F, 3.6569F, -8.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-13.7F, 15.2F, 14.0F));

		return LayerDefinition.create(meshdefinition, 16, 16);
	}
	
}