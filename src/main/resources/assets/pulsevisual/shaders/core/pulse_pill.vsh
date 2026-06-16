#version 150

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;

out vec2 vLocal;
out vec4 vColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    // UV0 несёт локальную координату фрагмента в "дизайнерских" пикселях
    // относительно центра пилюли (см. RoundedRectRenderer).
    vLocal = UV0;
    vColor = Color;
}
