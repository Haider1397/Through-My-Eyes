package com.example.engine3d

import android.opengl.GLES30

object FeltShaders {

    val FELT_VERTEX_SHADER = """#version 300 es
        uniform mat4 uMVP;
        uniform mat4 uModel;
        uniform float uTime;
        uniform float uWindStrength;
        
        layout(location = 0) in vec3 aPos;
        layout(location = 1) in vec3 aNormal;
        layout(location = 2) in float aSway;
        
        out vec3 vWorldPos;
        out vec3 vNormal;
        out float vSway;
        
        void main() {
            vec3 pos = aPos;
            if (aSway > 0.001) {
                float phase = uTime * 1.9 + (uModel[3][0] * 0.7) + (uModel[3][2] * 0.5);
                pos.x += sin(phase) * 0.08 * aSway * uWindStrength;
                pos.z += cos(phase * 0.85) * 0.06 * aSway * uWindStrength;
            }
            vec4 worldPos = uModel * vec4(pos, 1.0);
            vWorldPos = worldPos.xyz;
            vNormal = normalize(mat3(uModel) * aNormal);
            vSway = aSway;
            gl_Position = uMVP * vec4(pos, 1.0);
        }
    """.trimIndent()

    val FELT_FRAGMENT_SHADER = """#version 300 es
        precision mediump float;
        
        uniform vec3 uBaseColor;
        uniform vec3 uSunDir;
        uniform vec3 uSunColor;
        uniform float uAmbient;
        uniform vec3 uCameraPos;
        uniform vec3 uFogColor;
        uniform float uFogDensity;
        uniform float uAlpha;
        uniform float uFuzzyRim;
        uniform float uEmissive;
        uniform float uObserverGlow;
        
        in vec3 vWorldPos;
        in vec3 vNormal;
        in float vSway;
        
        out vec4 fragColor;
        
        float feltGrain(vec3 p) {
            float n1 = fract(sin(dot(floor(p * 26.0), vec3(12.9898, 78.233, 37.719))) * 43758.5453);
            float n2 = fract(sin(dot(floor(p * 64.0), vec3(39.346, 11.135, 83.155))) * 24634.6345);
            return (n1 * 0.6 + n2 * 0.4) - 0.5;
        }
        
        void main() {
            vec3 n = normalize(vNormal);
            vec3 l = normalize(uSunDir);
            vec3 v = normalize(uCameraPos - vWorldPos);
            
            // Soft matte felt wrap lighting (no plastic specular)
            float ndotl = dot(n, l);
            float wrap = clamp((ndotl + 0.45) / 1.45, 0.0, 1.0);
            
            // Tactile wool/felt grain modulation
            float grain = feltGrain(vWorldPos) * 0.075;
            vec3 feltColor = clamp(uBaseColor + vec3(grain), 0.0, 1.0);
            
            // Fuzzy chenille rim sheen
            float fresnel = pow(1.0 - max(dot(n, v), 0.0), 2.4);
            vec3 rimColor = mix(feltColor * 1.35, uSunColor, 0.42);
            
            vec3 lit = feltColor * (uAmbient + wrap * uSunColor * 0.72) + rimColor * fresnel * uFuzzyRim;
            lit += feltColor * uEmissive;
            
            if (uObserverGlow > 0.01) {
                vec3 mistGlow = vec3(0.83, 0.88, 0.94);
                lit = mix(lit, mistGlow, fresnel * 0.65 * uObserverGlow);
            }
            
            float dist = length(uCameraPos - vWorldPos);
            float fogFactor = clamp(1.0 - exp(-dist * uFogDensity), 0.0, 0.85);
            vec3 finalColor = mix(lit, uFogColor, fogFactor);
            
            fragColor = vec4(finalColor, uAlpha);
        }
    """.trimIndent()

    val SKY_VERTEX_SHADER = """#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUv;
        void main() {
            vUv = aPos * 0.5 + 0.5;
            gl_Position = vec4(aPos, 0.999, 1.0);
        }
    """.trimIndent()

    val SKY_FRAGMENT_SHADER = """#version 300 es
        precision mediump float;
        uniform vec3 uSkyTop;
        uniform vec3 uSkyBottom;
        uniform vec3 uSunColor;
        uniform float uSunGlow;
        in vec2 vUv;
        out vec4 fragColor;
        void main() {
            float t = smoothstep(0.15, 0.95, vUv.y);
            vec3 col = mix(uSkyBottom, uSkyTop, t);
            float d = distance(vUv, vec2(0.76, 0.78));
            float sunDisc = smoothstep(0.16, 0.02, d) * uSunGlow;
            col += uSunColor * sunDisc * 0.48;
            fragColor = vec4(col, 1.0);
        }
    """.trimIndent()

    fun compileProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vsSource)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fsSource)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vs)
        GLES30.glAttachShader(prog, fs)
        GLES30.glLinkProgram(prog)
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        return shader
    }
}
