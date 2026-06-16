#version 330

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

in vec4 vertexColor;
in vec2 vCorner;

out vec4 fragColor;

// RADIUS_PX задаётся через RenderPipeline.Builder.withShaderDefine на стороне Java.

void main() {
    vec2 perPixel = max(fwidth(vCorner), vec2(1e-5));
    vec2 halfExt = 1.0 / perPixel;
    vec2 p = vCorner * halfExt;
    float maxr = min(halfExt.x, halfExt.y);
    float r = min(RADIUS_PX, maxr);
    vec2 q = abs(p) - (halfExt - vec2(r));
    float sdf = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
    float coverage = clamp(0.5 - sdf, 0.0, 1.0);

    vec4 base = vertexColor * ColorModulator;
    if (base.a == 0.0) discard;
    fragColor = vec4(base.rgb, base.a * coverage);
    if (fragColor.a < 0.001) discard;
}
