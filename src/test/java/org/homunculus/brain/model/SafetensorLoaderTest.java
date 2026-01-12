package org.homunculus.brain.model;



import com.fasterxml.jackson.databind.ObjectMapper;
import org.homunculus.brain.internal.model.SafetensorLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SafetensorLoaderTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @Test
  void shouldMapFileAndReadHeaderCorrectly(@TempDir Path tempDir) throws IOException {
    // 1. Preparar metadatos "Fake"
    Path modelPath = tempDir.resolve("fake_model.safetensors");
    Map<String, Object> metadata = Map.of(
        "test.tensor", Map.of("dtype", "F32", "shape", new int[]{2, 2}, "offsets", new int[]{0, 16})
    );
    byte[] jsonBytes = mapper.writeValueAsBytes(metadata);

    // 2. Escribir archivo binario (8 bytes de tamaño LE + JSON)
    ByteBuffer buffer = ByteBuffer.allocate(8 + jsonBytes.length).order(ByteOrder.LITTLE_ENDIAN);
    buffer.putLong(jsonBytes.length);
    buffer.put(jsonBytes);
    Files.write(modelPath, buffer.array());

    // 3. Ejecutar Lógica de Producción usando Panama
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment segment = SafetensorLoader.mapModelFile(modelPath, arena);
      String headerJson = SafetensorLoader.readHeader(segment);
      Map<String, Map<String, Object>> parsed = SafetensorLoader.parseMetadata(headerJson);

      // 4. Aserciones
      assertThat(headerJson).contains("test.tensor");
      assertThat(parsed).containsKey("test.tensor");
      assertThat(parsed.get("test.tensor")).containsEntry("dtype", "F32");
    }
  }
}