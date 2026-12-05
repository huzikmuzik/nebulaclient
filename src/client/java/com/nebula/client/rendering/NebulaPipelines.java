package com.nebula.client.rendering;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.nebula.client.NebulaClient;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.List;

/** All custom GPU pipelines and the vertex format used by the SDF shape engine. */
public final class NebulaPipelines {
	public static final VertexFormat SHAPE_FORMAT = VertexFormat.builder(0)
		.addAttribute(DefaultVertexFormat.POSITION_SEMANTIC_NAME, GpuFormat.RGB32_FLOAT)
		.addAttribute(DefaultVertexFormat.COLOR_SEMANTIC_NAME, GpuFormat.RGBA8_UNORM)
		.addAttribute(DefaultVertexFormat.UV0_SEMANTIC_NAME, GpuFormat.RG32_FLOAT)
		.addAttribute("RectData", GpuFormat.RGBA32_FLOAT)
		.addAttribute("BorderColor", GpuFormat.RGBA8_UNORM)
		.addAttribute("ShapeParams", GpuFormat.RGBA32_FLOAT)
		.build();
	public static final VertexFormat EMPTY_FORMAT = VertexFormat.builder(0).build();
	private static final BindGroupLayout BLUR_CONFIG_LAYOUT = BindGroupLayout.builder()
		.withUniform("BlurConfig", UniformType.UNIFORM_BUFFER)
		.build();
	public static final VertexFormatElement RECT_DATA = SHAPE_FORMAT.getElement("RectData");
	public static final VertexFormatElement BORDER_COLOR = SHAPE_FORMAT.getElement("BorderColor");
	public static final VertexFormatElement SHAPE_PARAMS = SHAPE_FORMAT.getElement("ShapeParams");

	public static final RenderPipeline SHAPE = RenderPipeline.builder()
		.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withLocation(id("pipeline/shape"))
		.withVertexShader(id("core/shape"))
		.withFragmentShader(id("core/shape"))
		.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
		.withVertexBinding(0, SHAPE_FORMAT).withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
		.build();

	public static final RenderPipeline GLASS = RenderPipeline.builder()
		.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withBindGroupLayout(BindGroupLayouts.GLOBALS)
		.withLocation(id("pipeline/glass"))
		.withVertexShader(id("core/shape"))
		.withFragmentShader(id("core/glass"))
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
		.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
		.withVertexBinding(0, SHAPE_FORMAT).withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
		.build();

	public static final RenderPipeline GAUSSIAN = post("gaussian", true).build();
	public static final RenderPipeline DOWNSAMPLE = post("downsample", false).build();
	public static final RenderPipeline COMPOSITE_ADD = post("composite", true).withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE)).build();
	/** Soft-knee bright pass feeding the whole-frame world bloom. Radius = threshold. */
	public static final RenderPipeline BRIGHTPASS = post("brightpass", true).build();

	public static final RenderPipeline ORB = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withLocation(id("pipeline/orb"))
		.withVertexShader(id("core/orb"))
		.withFragmentShader(id("core/orb"))
		.withVertexBinding(0, DefaultVertexFormat.POSITION).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
		.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true))
		.withCull(false)
		.build();

	/** Same shading, rendered into the emissive buffer against the scene depth without writing it. */
	public static final RenderPipeline ORB_EMISSIVE = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withLocation(id("pipeline/orb_emissive"))
		.withVertexShader(id("core/orb"))
		.withFragmentShader(id("core/orb"))
		.withVertexBinding(0, DefaultVertexFormat.POSITION).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
		.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
		.withCull(false)
		.build();

	public static final RenderPipeline ORB_HALO = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withLocation(id("pipeline/orb_halo"))
		.withVertexShader(id("core/orb_halo"))
		.withFragmentShader(id("core/orb_halo"))
		.withVertexBinding(0, DefaultVertexFormat.POSITION).withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
		.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
		.withCull(false)
		.build();

	public static final RenderPipeline TRAIL = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
		.withLocation(id("pipeline/trail"))
		.withVertexShader(id("core/trail"))
		.withFragmentShader(id("core/trail"))
		.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
		.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
		.withCull(false)
		.build();

	/** Additive, depth-tested world quads whose shape comes entirely from the fragment shader. */
	public static final RenderPipeline GLOW_RING = glowQuad("glow_ring");
	public static final RenderPipeline GLOW_SPARK = glowQuad("glow_spark");
	public static final RenderPipeline BLOCK_GLOW = glowQuad("block_glow");

	/** Full-screen far-plane passes that only touch sky pixels (see sky.vsh). */
	public static final RenderPipeline SKY = skyPass("sky", BlendFunction.TRANSLUCENT);
	public static final RenderPipeline AURORA = skyPass("aurora", BlendFunction.ADDITIVE);
	/** Custom sun and moon on the far plane, angle-based so terrain occludes them (see celestial.fsh). */
	public static final RenderPipeline CELESTIAL = skyPass("celestial", BlendFunction.TRANSLUCENT);

	/** Energy feather blades attached to players. */
	public static final RenderPipeline WINGS = glowQuad("wings");

	/** Fresnel shield bubble over sphere geometry (reuses the orb vertex shader). */
	public static final RenderPipeline SHIELD = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
			.withLocation(id("pipeline/shield"))
			.withVertexShader(id("core/orb"))
			.withFragmentShader(id("core/shield"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
			.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
			.withCull(false)
			.build();

	public static final List<RenderPipeline> ALL = List.of(SHAPE, GLASS, GAUSSIAN, DOWNSAMPLE, COMPOSITE_ADD, BRIGHTPASS, ORB, ORB_EMISSIVE, ORB_HALO, TRAIL,
		GLOW_RING, GLOW_SPARK, BLOCK_GLOW, SKY, AURORA, CELESTIAL, WINGS, SHIELD);

	private static RenderPipeline skyPass(String fragment, BlendFunction blend) {
		return RenderPipeline.builder()
			.withBindGroupLayout(BindGroupLayouts.GLOBALS)
			.withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.FOG)
			.withLocation(id("pipeline/" + fragment))
			.withVertexShader(id("core/sky"))
			.withFragmentShader(id("core/" + fragment))
			.withVertexBinding(0, EMPTY_FORMAT).withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withColorTargetState(new ColorTargetState(blend))
			.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
			.withCull(false)
			.build();
	}

	private static RenderPipeline glowQuad(String name) {
		return RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
			.withLocation(id("pipeline/" + name))
			.withVertexShader(id("core/trail"))
			.withFragmentShader(id("core/" + name))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
			.withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
			.withCull(false)
			.build();
	}

	private static boolean verified;

	private NebulaPipelines() {
	}

	/**
	 * Compiles every pipeline once and logs the result, so a broken shader is reported instead of silently drawing nothing.
	 * Must only run after the resource reload, otherwise shader sources are not available yet.
	 */
	public static void verifyOnce() {
		if (verified || Minecraft.getInstance().gui.overlay() != null) {
			return;
		}
		verified = true;
		int ok = 0;
		for (RenderPipeline pipeline : ALL) {
			if (RenderSystem.getDevice().precompilePipeline(pipeline).isValid()) {
				ok++;
			} else {
				NebulaClient.LOGGER.error("[Nebula] Shader pipeline {} failed to compile", pipeline.getLocation());
			}
		}
		NebulaClient.LOGGER.info("[Nebula] GPU pipelines compiled: {}/{}", ok, ALL.size());
	}

	private static RenderPipeline.Builder post(String name, boolean configUniform) {
		RenderPipeline.Builder builder = RenderPipeline.builder()
			.withLocation(id("pipeline/post_" + name))
			.withVertexShader(Identifier.withDefaultNamespace("core/screenquad"))
			.withFragmentShader(id("post/" + name))
			.withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
			.withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
			.withVertexBinding(0, EMPTY_FORMAT).withPrimitiveTopology(PrimitiveTopology.TRIANGLES);
		if (configUniform) {
			builder.withBindGroupLayout(BLUR_CONFIG_LAYOUT);
		}
		return builder;
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, path);
	}

}
