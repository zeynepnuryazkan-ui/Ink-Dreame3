package com.example.ui.gl

import android.opengl.GLES20
import android.opengl.Matrix
import android.util.Log

class GlShaderProgram {
    var programId: Int = 0
        private set

    var aPositionLoc: Int = -1
        private set
    var aNormalLoc: Int = -1
        private set

    private var uMvpMatrixLoc: Int = -1
    private var uModelMatrixLoc: Int = -1
    private var uNormalMatrixLoc: Int = -1
    private var uColorLoc: Int = -1
    private var uSpecularLoc: Int = -1
    private var uEmissionLoc: Int = -1
    private var uSkinSubsurfaceLoc: Int = -1
    private var uRimStrengthLoc: Int = -1
    private var uSunDirLoc: Int = -1
    private var uSunColorLoc: Int = -1
    private var uSkyColorLoc: Int = -1
    private var uGroundColorLoc: Int = -1
    private var uCamPosLoc: Int = -1
    private var uFogColorLoc: Int = -1
    private var uFogStartLoc: Int = -1
    private var uFogEndLoc: Int = -1

    private val modelScratch = FloatArray(16)
    private val mvpScratch = FloatArray(16)
    private val invModelScratch = FloatArray(16)
    private val normalMatScratch = FloatArray(16)

    fun compile() {
        val vert = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val frag = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vert)
        GLES20.glAttachShader(prog, frag)
        GLES20.glLinkProgram(prog)
        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            Log.e("GlShaderProgram", "Link error: ${GLES20.glGetProgramInfoLog(prog)}")
        }
        GLES20.glDeleteShader(vert)
        GLES20.glDeleteShader(frag)

        programId = prog
        aPositionLoc = GLES20.glGetAttribLocation(prog, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(prog, "aNormal")

        uMvpMatrixLoc = GLES20.glGetUniformLocation(prog, "uMVPMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(prog, "uModelMatrix")
        uNormalMatrixLoc = GLES20.glGetUniformLocation(prog, "uNormalMatrix")
        uColorLoc = GLES20.glGetUniformLocation(prog, "uColor")
        uSpecularLoc = GLES20.glGetUniformLocation(prog, "uSpecular")
        uEmissionLoc = GLES20.glGetUniformLocation(prog, "uEmission")
        uSkinSubsurfaceLoc = GLES20.glGetUniformLocation(prog, "uSkinSubsurface")
        uRimStrengthLoc = GLES20.glGetUniformLocation(prog, "uRimStrength")
        uSunDirLoc = GLES20.glGetUniformLocation(prog, "uSunDir")
        uSunColorLoc = GLES20.glGetUniformLocation(prog, "uSunColor")
        uSkyColorLoc = GLES20.glGetUniformLocation(prog, "uSkyColor")
        uGroundColorLoc = GLES20.glGetUniformLocation(prog, "uGroundColor")
        uCamPosLoc = GLES20.glGetUniformLocation(prog, "uCamPos")
        uFogColorLoc = GLES20.glGetUniformLocation(prog, "uFogColor")
        uFogStartLoc = GLES20.glGetUniformLocation(prog, "uFogStart")
        uFogEndLoc = GLES20.glGetUniformLocation(prog, "uFogEnd")
    }

    fun use() {
        GLES20.glUseProgram(programId)
    }

    fun setEnvironment(
        sunDir: FloatArray,
        sunColor: FloatArray,
        skyColor: FloatArray,
        groundColor: FloatArray,
        camPos: FloatArray,
        fogColor: FloatArray,
        fogStart: Float,
        fogEnd: Float
    ) {
        GLES20.glUniform3fv(uSunDirLoc, 1, sunDir, 0)
        GLES20.glUniform3fv(uSunColorLoc, 1, sunColor, 0)
        GLES20.glUniform3fv(uSkyColorLoc, 1, skyColor, 0)
        GLES20.glUniform3fv(uGroundColorLoc, 1, groundColor, 0)
        GLES20.glUniform3fv(uCamPosLoc, 1, camPos, 0)
        GLES20.glUniform3fv(uFogColorLoc, 1, fogColor, 0)
        GLES20.glUniform1f(uFogStartLoc, fogStart)
        GLES20.glUniform1f(uFogEndLoc, fogEnd)
    }

    fun drawMesh(
        mesh: MeshBuffer,
        vpMatrix: FloatArray,
        modelMatrix: FloatArray,
        rgba: FloatArray,
        specular: Float = 0.16f,
        emission: Float = 0.0f,
        skinSubsurface: Float = 0.0f,
        rimStrength: Float = 0.0f
    ) {
        Matrix.multiplyMM(mvpScratch, 0, vpMatrix, 0, modelMatrix, 0)
        if (Matrix.invertM(invModelScratch, 0, modelMatrix, 0)) {
            Matrix.transposeM(normalMatScratch, 0, invModelScratch, 0)
        } else {
            System.arraycopy(modelMatrix, 0, normalMatScratch, 0, 16)
        }

        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpScratch, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uNormalMatrixLoc, 1, false, normalMatScratch, 0)
        GLES20.glUniform4fv(uColorLoc, 1, rgba, 0)
        GLES20.glUniform1f(uSpecularLoc, specular)
        GLES20.glUniform1f(uEmissionLoc, emission)
        if (uSkinSubsurfaceLoc >= 0) GLES20.glUniform1f(uSkinSubsurfaceLoc, skinSubsurface)
        if (uRimStrengthLoc >= 0) GLES20.glUniform1f(uRimStrengthLoc, rimStrength)

        mesh.draw(aPositionLoc, aNormalLoc)
    }

    fun buildModelMatrix(
        tx: Float,
        ty: Float,
        tz: Float,
        rotYDeg: Float = 0f,
        rotXDeg: Float = 0f,
        rotZDeg: Float = 0f,
        sx: Float = 1f,
        sy: Float = 1f,
        sz: Float = 1f,
        out: FloatArray = modelScratch
    ): FloatArray {
        Matrix.setIdentityM(out, 0)
        Matrix.translateM(out, 0, tx, ty, tz)
        if (rotYDeg != 0f) Matrix.rotateM(out, 0, rotYDeg, 0f, 1f, 0f)
        if (rotXDeg != 0f) Matrix.rotateM(out, 0, rotXDeg, 1f, 0f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(out, 0, rotZDeg, 0f, 0f, 1f)
        Matrix.scaleM(out, 0, sx, sy, sz)
        return out
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("GlShaderProgram", "Shader compile error: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            uniform mat4 uNormalMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec4 wp = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = wp.xyz;
                vWorldNormal = normalize((uNormalMatrix * vec4(aNormal, 0.0)).xyz);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform float uSpecular;
            uniform float uEmission;
            uniform float uSkinSubsurface;
            uniform float uRimStrength;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform vec3 uSkyColor;
            uniform vec3 uGroundColor;
            uniform vec3 uCamPos;
            uniform vec3 uFogColor;
            uniform float uFogStart;
            uniform float uFogEnd;
            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            void main() {
                vec3 N = normalize(vWorldNormal);
                vec3 L = normalize(uSunDir);
                vec3 V = normalize(uCamPos - vWorldPos);
                vec3 H = normalize(L + V);

                // Grounded contact ambient occlusion + soft sky/ground hemisphere bounce
                float groundAo = mix(0.74, 1.0, smoothstep(-0.04, 0.78, vWorldPos.y));
                float hemi = N.y * 0.5 + 0.5;
                vec3 bounceAmb = mix(uGroundColor * 1.12, uSkyColor * 1.06, hemi);
                vec3 ambient = bounceAmb * (0.60 * groundAo);

                float ndotl = dot(N, L);
                float diff = max(ndotl, 0.0);
                float wrapDiff = max((ndotl + uSkinSubsurface) / (1.0 + uSkinSubsurface), 0.0);
                float finalDiff = mix(diff, wrapDiff, step(0.01, uSkinSubsurface));
                float backFill = max(dot(N, normalize(vec3(-L.x, 0.42, -L.z))), 0.0) * 0.28;
                vec3 diffuse = uSunColor * (finalDiff * 0.78 + backFill * groundAo);

                // Crisp specular highlight + gentle broad satin sheen
                float ndoth = max(dot(N, H), 0.0);
                float crispSpec = pow(ndoth, 36.0) * uSpecular * max(wrapDiff, 0.18);
                float satinSheen = pow(ndoth, 10.0) * (uSpecular * 0.18) * max(hemi, 0.25);
                vec3 specLight = mix(uSunColor, vec3(1.0, 0.98, 0.94), 0.65) * (crispSpec + satinSheen);

                // Warm skin subsurface glow along shadow terminator + crisp Fresnel silhouette rim
                float term = pow(1.0 - abs(ndotl), 2.1) * uSkinSubsurface;
                vec3 sssGlow = vec3(0.94, 0.38, 0.28) * (term * 0.24);
                float rim = pow(1.0 - max(dot(N, V), 0.0), 2.6) * max(uRimStrength, 0.06);
                vec3 rimLight = mix(uSkyColor, vec3(1.0, 0.95, 0.88), 0.55) * rim;

                vec3 lit = uColor.rgb * (ambient + diffuse + uEmission) + sssGlow + rimLight + specLight;

                float dist = length(uCamPos - vWorldPos);
                float fogFactor = clamp((dist - uFogStart) / max(uFogEnd - uFogStart, 1.0), 0.0, 1.0);
                vec3 finalRgb = mix(lit, uFogColor, fogFactor);
                gl_FragColor = vec4(finalRgb, uColor.a);
            }
        """
    }
}
