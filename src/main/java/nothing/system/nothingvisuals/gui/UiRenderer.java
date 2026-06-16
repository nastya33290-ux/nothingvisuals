package nothing.system.nothingvisuals.gui;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class UiRenderer {
    private UiRenderer() {}

    private static final Identifier SHADER = Identifier.of("nothingvisuals", "core/rounded_rect");
    private static final Identifier TINT_SHADER = Identifier.of("nothingvisuals", "core/tinted_icon");
    private static final ConcurrentMap<Integer, RenderPipeline> CACHE = new ConcurrentHashMap<>();
    private static volatile RenderPipeline TINTED_ICON;

    /** Множитель: дизайн-px радиуса -> экранные px (UI масштабируется матрицей). */
    public static volatile float uiScale = 1f;

    public static RenderPipeline pipelineForRadius(int radius) {
        int r = Math.max(0, radius);
        return CACHE.computeIfAbsent(r, rr ->
                RenderPipelines.register(
                        RenderPipeline.builder()
                                .withLocation(Identifier.of("nothingvisuals", "rounded_rect_r" + rr))
                                .withVertexShader(SHADER)
                                .withFragmentShader(SHADER)
                                .withVertexFormat(VertexFormats.POSITION_COLOR, VertexFormat.DrawMode.QUADS)
                                .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                                .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                                .withShaderDefine("RADIUS_PX", (float) rr)
                                .withBlend(BlendFunction.TRANSLUCENT)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                .withColorWrite(true)
                                .build()
                )
        );
    }

    public static RenderPipeline tintedIconPipeline() {
        RenderPipeline p = TINTED_ICON;
        if (p != null) return p;
        synchronized (UiRenderer.class) {
            if (TINTED_ICON == null) {
                TINTED_ICON = RenderPipelines.register(
                        RenderPipeline.builder()
                                .withLocation(Identifier.of("nothingvisuals", "tinted_icon"))
                                .withVertexShader(TINT_SHADER)
                                .withFragmentShader(TINT_SHADER)
                                .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, VertexFormat.DrawMode.QUADS)
                                .withSampler("Sampler0")
                                .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
                                .withUniform("Projection", UniformType.UNIFORM_BUFFER)
                                .withBlend(BlendFunction.TRANSLUCENT)
                                .withCull(false)
                                .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                                .withColorWrite(true)
                                .build()
                );
            }
            return TINTED_ICON;
        }
    }

    /** Закруглённый прямоугольник. Радиус в дизайн-px, домножается на uiScale; шейдер клампит к half. */
    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int colorArgb) {
        int r = Math.max(0, Math.min(240, Math.round(radius * uiScale)));
        ctx.fill(pipelineForRadius(r), x, y, x + w, y + h, colorArgb);
    }

    /** Тонкая палка с произвольным углом, центр в (cx,cy). */
    public static void rotatedBar(DrawContext ctx, float cx, float cy, float length, float thickness, float radians, int colorArgb) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, cy);
        ctx.getMatrices().rotate(radians);
        int hl = Math.round(length / 2f);
        int ht = Math.max(1, Math.round(thickness / 2f));
        ctx.fill(-hl, -ht, hl, ht == 0 ? 1 : ht, colorArgb);
        ctx.getMatrices().popMatrix();
    }

    /** Иконка любым цветом (использует только альфу текстуры). */
    public static void tintedTexture(DrawContext ctx, Identifier tex, int x, int y, int w, int h, int colorArgb) {
        ctx.drawTexture(tintedIconPipeline(), tex, x, y, 0f, 0f, w, h, w, h, colorArgb);
    }
}
