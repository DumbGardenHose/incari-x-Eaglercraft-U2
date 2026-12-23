#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
in vec3 InstancePosition;
in vec4 InstanceRotation;
in float InstanceScale;
in vec4 InstanceUv;
in vec4 InstanceColor;
in ivec2 InstanceLight;
uniform sampler2D Sampler2;
out float sphericalVertexDistance;
out float cylindricalVertexDistance;
out vec2 texCoord0;
out vec4 vertexColor;
void main() {
    int corner = gl_VertexID == 0 || gl_VertexID == 5 ? 0 :
                 gl_VertexID == 1 ? 1 : gl_VertexID == 2 || gl_VertexID == 3 ? 2 : 3;
    vec3 v = vec3(corner < 2 ? 1.0 : -1.0, corner == 0 || corner == 3 ? -1.0 : 1.0, 0.0);
    vec3 q = InstanceRotation.xyz;
    float w = InstanceRotation.w;
    float norm = dot(q,q) + w*w;
    vec3 rotated = ((w*w-dot(q,q))*v + 2.0*dot(q,v)*q + 2.0*w*cross(q,v)) / norm;
    vec3 pos = InstancePosition + rotated * InstanceScale;
    gl_Position = ProjMat * ModelViewMat * vec4(pos,1.0);
    sphericalVertexDistance = fog_spherical_distance(pos);
    cylindricalVertexDistance = fog_cylindrical_distance(pos);
    texCoord0 = vec2(corner < 2 ? InstanceUv.y : InstanceUv.x,
                     corner == 0 || corner == 3 ? InstanceUv.w : InstanceUv.z);
    vertexColor = InstanceColor * sample_lightmap(Sampler2,InstanceLight);
}
