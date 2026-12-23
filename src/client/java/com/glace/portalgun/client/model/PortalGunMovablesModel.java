package com.glace.portalgun.client.model;

import com.glace.portalgun.PortalGun;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class PortalGunMovablesModel {
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(PortalGun.id("movables"), "main");
	public final ModelPart core;
	public final ModelPart lever;

	public PortalGunMovablesModel(ModelPart root) {
		this.core = root.getChild("core");
		this.lever = root.getChild("lever");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition root = meshdefinition.getRoot();

		root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offset(0.0F, 8.0F, 4.0F));
		root.addOrReplaceChild("lever", CubeListBuilder.create().texOffs(0, 6).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offset(-4.5F, 13.7F, 6.5F));

		return LayerDefinition.create(meshdefinition, 16, 16);
	}
}
