package com.tyami.watelib.shader;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ShaderResourcesTest {
    private static final Path CORE = Path.of("src/main/resources/assets/watelib/shaders/core");

    @Test
    void everyRegisteredShaderShipsJsonAndFragment() {
        for (String name : ShaderRegistry.KNOWN_SHADERS) {
            Path json = CORE.resolve(name + ".json");
            Path fragment = CORE.resolve(name + ".fsh");
            assertTrue(Files.isRegularFile(json), name + ".json missing");
            assertTrue(Files.isRegularFile(fragment), name + ".fsh missing");
        }
    }

    @Test
    void sharedVertexProgramsShip() {
        assertTrue(Files.isRegularFile(CORE.resolve("shader_quad.vsh")));
        assertTrue(Files.isRegularFile(CORE.resolve("shader_text.vsh")));
    }

    @Test
    void shaderMetadataReferencesWatelibNamespaceAndMatchingFragment() throws Exception {
        for (String name : ShaderRegistry.KNOWN_SHADERS) {
            String json = Files.readString(CORE.resolve(name + ".json"), StandardCharsets.UTF_8);
            assertTrue(json.contains("\"vertex\": \"watelib:shader_"), name);
            assertTrue(json.contains("\"fragment\": \"watelib:" + name + "\""), name);
            String shader = name.startsWith("text_") ? "shader_text" : "shader_quad";
            assertTrue(json.contains("\"vertex\": \"watelib:" + shader + "\""), name);
        }
    }

    @Test
    void fragmentsWriteFragColorAndKeepBackwardsSafeGuards() throws Exception {
        for (String name : ShaderRegistry.KNOWN_SHADERS) {
            String fsh = Files.readString(CORE.resolve(name + ".fsh"), StandardCharsets.UTF_8);
            assertTrue(fsh.startsWith("#version 150"), name);
            assertTrue(fsh.contains("fragColor"), name);
            assertTrue(fsh.contains("out vec4 fragColor"), name);
        }
    }

    @Test
    void quadAndTextShaderListsCoverAllRegisteredShaders() {
        var all = new java.util.TreeSet<String>();
        all.addAll(ShaderRegistry.QUAD_SHADERS);
        all.addAll(ShaderRegistry.TEXT_SHADERS);
        assertEquals(new java.util.TreeSet<>(ShaderRegistry.KNOWN_SHADERS), all);

        for (String name : ShaderRegistry.TEXT_SHADERS) {
            assertTrue(name.startsWith("text_"), name);
        }
    }
}
