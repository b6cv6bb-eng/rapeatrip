package com.example.engine3d

import android.opengl.GLES30
import android.util.Log

class ShaderProgram(vertexSource: String, fragmentSource: String) {
    val programId: Int

    init {
        val vert = compileShader(GLES30.GL_VERTEX_SHADER, vertexSource)
        val frag = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSource)
        programId = GLES30.glCreateProgram()
        GLES30.glAttachShader(programId, vert)
        GLES30.glAttachShader(programId, frag)
        GLES30.glLinkProgram(programId)
        val status = IntArray(1)
        GLES30.glGetProgramiv(programId, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("ShaderProgram", "Link error: ${GLES30.glGetProgramInfoLog(programId)}")
        }
        GLES30.glDeleteShader(vert)
        GLES30.glDeleteShader(frag)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("ShaderProgram", "Compile error: ${GLES30.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    fun use() {
        GLES30.glUseProgram(programId)
    }

    fun getUniformLocation(name: String): Int = GLES30.glGetUniformLocation(programId, name)

    fun dispose() {
        GLES30.glDeleteProgram(programId)
    }

    companion object {
        const val WORLD_VERTEX_SHADER = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec4 aColor;

uniform mat4 uMVP;
uniform mat4 uModel;
uniform mat3 uNormalMat;

out vec3 vWorldPos;
out vec3 vNormal;
out vec4 vColor;

void main() {
    vec4 worldPos = uModel * vec4(aPosition, 1.0);
    vWorldPos = worldPos.xyz;
    vNormal = normalize(uNormalMat * aNormal);
    vColor = aColor;
    gl_Position = uMVP * vec4(aPosition, 1.0);
}
"""

        const val WORLD_FRAGMENT_SHADER = """#version 300 es
precision highp float;

in vec3 vWorldPos;
in vec3 vNormal;
in vec4 vColor;

uniform vec3 uCameraPos;
uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform vec3 uSkyAmbient;
uniform vec3 uGroundAmbient;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform float uTime;

// Car headlights & local point light
uniform vec3 uHeadlightPos;
uniform vec3 uHeadlightDir;
uniform float uHeadlightPower;
uniform vec3 uLocalLightPos;
uniform vec3 uLocalLightColor;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

void main() {
    vec3 N = normalize(vNormal);
    vec3 V = normalize(uCameraPos - vWorldPos);
    vec3 L = normalize(uSunDir);

    float matHint = vColor.a;
    vec3 baseRgb = vColor.rgb;

    // Emissive surfaces (lights, neon, brake/headlights, radio beacons)
    if (matHint < 0.55) {
        fragColor = vec4(baseRgb * 1.25, 1.0);
        return;
    }

    // Subtle procedural world-space detail for matte terrain & asphalt (matHint > 0.92)
    if (matHint > 0.92) {
        float grain = hash21(floor(vWorldPos.xz * 2.2));
        float strata = sin(vWorldPos.y * 1.9 + vWorldPos.x * 0.08) * 0.04;
        baseRgb *= (0.94 + grain * 0.09 + strata * (1.0 - abs(N.y)));
    }

    // Wrap diffuse + hemisphere ambient
    float ndotl = dot(N, L);
    float diffuse = max(ndotl * 0.78 + 0.22, 0.0);
    float hemi = N.y * 0.5 + 0.5;
    vec3 ambient = mix(uGroundAmbient, uSkyAmbient, hemi);

    // Specular & Fresnel rim for clearcoat car paint (0.72..0.90) & chrome/glass (0.58..0.71)
    vec3 H = normalize(L + V);
    float specPow = (matHint < 0.72) ? 64.0 : ((matHint < 0.91) ? 36.0 : 8.0);
    float specStrength = (matHint < 0.72) ? 0.85 : ((matHint < 0.91) ? 0.45 : 0.04);
    float spec = pow(max(dot(N, H), 0.0), specPow) * specStrength;

    float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0);
    vec3 rim = uSkyAmbient * fresnel * ((matHint < 0.91) ? 0.45 : 0.08);

    vec3 lit = baseRgb * (ambient + uSunColor * diffuse) + uSunColor * spec + rim;

    // Station Wagon Headlights spotlight
    if (uHeadlightPower > 0.01) {
        vec3 toFrag = vWorldPos - uHeadlightPos;
        float dist = length(toFrag);
        if (dist < 68.0 && dist > 0.3) {
            vec3 dirToFrag = toFrag / dist;
            float cone = smoothstep(0.68, 0.93, dot(dirToFrag, normalize(uHeadlightDir)));
            float atten = 1.0 / (1.0 + 0.032 * dist + 0.0022 * dist * dist);
            float hDiff = max(dot(N, -dirToFrag), 0.15);
            lit += baseRgb * vec3(1.05, 0.94, 0.72) * cone * atten * hDiff * uHeadlightPower * 2.4;
        }
    }

    // Nearby atmospheric lamp / fire / beacon point light
    vec3 toLocal = uLocalLightPos - vWorldPos;
    float lDist = length(toLocal);
    if (lDist < 28.0) {
        float lAtten = 1.0 / (1.0 + 0.12 * lDist + 0.018 * lDist * lDist);
        float lDiff = max(dot(N, normalize(toLocal)), 0.2);
        lit += baseRgb * uLocalLightColor * lAtten * lDiff * 1.4;
    }

    // Atmospheric distance & sun-haze fog
    float camDist = length(uCameraPos - vWorldPos);
    float fogFactor = 1.0 - exp(-pow(camDist * uFogDensity, 1.35));
    fogFactor = clamp(fogFactor, 0.0, 1.0);
    float sunGlow = pow(max(dot(-V, L), 0.0), 6.0) * 0.35;
    vec3 finalFog = uFogColor + uSunColor * sunGlow;

    vec3 outColor = mix(lit, finalFog, fogFactor);
    // Subtle warm filmic tone mapping
    outColor = outColor / (outColor + vec3(0.85)) * 1.18;
    fragColor = vec4(clamp(outColor, 0.0, 1.0), 1.0);
}
"""

        const val SKY_VERTEX_SHADER = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPosition;
uniform mat4 uMVP;
out vec3 vDir;
void main() {
    vDir = normalize(aPosition);
    gl_Position = uMVP * vec4(aPosition, 1.0);
}
"""

        const val SKY_FRAGMENT_SHADER = """#version 300 es
precision highp float;
in vec3 vDir;
uniform vec3 uSkyTop;
uniform vec3 uSkyMid;
uniform vec3 uSkyHorizon;
uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform float uNightFactor;
uniform float uTime;
out vec4 fragColor;

float starHash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

void main() {
    vec3 d = normalize(vDir);
    float h = clamp(d.y, 0.0, 1.0);
    vec3 sky = mix(uSkyHorizon, uSkyMid, smoothstep(0.0, 0.28, h));
    sky = mix(sky, uSkyTop, smoothstep(0.24, 0.88, h));

    // Sun disc + warm atmospheric scattering
    vec3 sDir = normalize(uSunDir);
    float sunCos = max(dot(d, sDir), 0.0);
    float sunHalo = pow(sunCos, 10.0) * (0.45 - 0.32 * uNightFactor);
    float sunDisc = smoothstep(0.9965, 0.9988, sunCos) * (1.0 - uNightFactor * 0.9);
    sky += uSunColor * (sunHalo + sunDisc * 2.0);

    // Night Crescent Moon & Twinkling Stars
    if (uNightFactor > 0.05 && d.y > 0.02) {
        vec3 moonDir = normalize(vec3(-0.42, 0.44, 0.79));
        float mCos = dot(d, moonDir);
        float moonBody = smoothstep(0.9972, 0.9984, mCos);
        vec3 cutDir = normalize(moonDir + vec3(0.028, 0.018, 0.0));
        float cutMask = smoothstep(0.9974, 0.9985, dot(d, cutDir));
        float crescent = max(moonBody - cutMask, 0.0);
        sky += vec3(0.95, 0.93, 0.86) * crescent * uNightFactor * 1.4;

        // Stars
        vec3 starGrid = floor(d * 210.0);
        float st = starHash(starGrid);
        if (st > 0.9935) {
            float twinkle = 0.65 + 0.35 * sin(uTime * 2.5 + st * 90.0);
            sky += vec3(0.9, 0.92, 1.0) * smoothstep(0.04, 0.25, d.y) * uNightFactor * twinkle * 0.9;
        }
    }

    fragColor = vec4(clamp(sky, 0.0, 1.0), 1.0);
}
"""
    }
}
