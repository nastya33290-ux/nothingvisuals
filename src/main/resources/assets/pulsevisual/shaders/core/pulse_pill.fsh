#version 150

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 vLocal;
in vec4 vColor;

out vec4 fragColor;

// --- Параметры пилюли (в "дизайнерских" пикселях, совпадают с layout в Java) ---
const vec2  RECT_HALF = vec2(130.0, 18.5); // половина от 260 x 37
const float RADIUS    = 17.0;              // corner radius
const float AA        = 1.2;               // ширина сглаживания края, px

// Drop Shadow по ТЗ: Spread 4.5, Blur 8, Position X0 Y1, #000000 25%
const vec2  SH_OFFSET = vec2(0.0, 1.0);
const float SH_BLUR   = 8.0;
const float SH_SPREAD = 4.5;
const vec3  SH_RGB    = vec3(0.0, 0.0, 0.0);
const float SH_ALPHA  = 0.25;

// Знаковое расстояние до скруглённого прямоугольника (SDF).
float sdRoundBox(vec2 p, vec2 b, float r) {
    vec2 q = abs(p) - b + vec2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, vec2(0.0))) - r;
}

void main() {
    // 1) Заливка скруглённого прямоугольника
    float dFill = sdRoundBox(vLocal, RECT_HALF, RADIUS);
    float fillA = 1.0 - smoothstep(0.0, AA, dFill);

    // 2) Тень: бокс расширен на spread, смещён на offset, мягкий край = blur
    float dShadow = sdRoundBox(vLocal - SH_OFFSET, RECT_HALF + vec2(SH_SPREAD), RADIUS + SH_SPREAD);
    float shadowA = (1.0 - smoothstep(0.0, SH_BLUR, dShadow)) * SH_ALPHA;

    // 3) Композитинг "fill over shadow" (straight alpha)
    vec4 fill   = vec4(vColor.rgb, vColor.a * fillA);
    vec4 shadow = vec4(SH_RGB, shadowA);

    float outA = fill.a + shadow.a * (1.0 - fill.a);
    vec3 outRGB = fill.rgb * fill.a + shadow.rgb * shadow.a * (1.0 - fill.a);
    outRGB = outA > 0.0001 ? outRGB / outA : vec3(0.0);

    fragColor = vec4(outRGB, outA) * ColorModulator;
    if (fragColor.a < 0.001) {
        discard;
    }
}
