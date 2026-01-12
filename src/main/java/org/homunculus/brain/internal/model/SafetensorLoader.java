package org.homunculus.brain.internal.model;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.lang.foreign.ValueLayout;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.nio.ByteOrder;
import java.util.Map;
import org.homunculus.brain.internal.observability.TensorLogEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class SafetensorLoader {

  private static final ValueLayout.OfLong JAVA_LONG_LE = ValueLayout.JAVA_LONG.withOrder(ByteOrder.LITTLE_ENDIAN);
  private static final Logger log = LoggerFactory.getLogger(SafetensorLoader.class);
  private static final ObjectMapper MAPPER = new ObjectMapper();


  private SafetensorLoader() {}


  /**
   * Mapea un archivo .safetensors a un segmento de memoria inmutable.
   * @param path Ruta al archivo del modelo (ej: model.safetensors).
   * @param arena El ciclo de vida de esta memoria (generalmente la sesión del Homúnculo).
   */

  public static MemorySegment mapModelFile(Path path, Arena arena) throws IOException {
    try (FileChannel channel = FileChannel.open(path, StandardOpenOption.READ)) {
      MemorySegment segment = channel.map(FileChannel.MapMode.READ_ONLY, 0, channel.size(), arena);

      // Observabilidad: Archivo vinculado a memoria física
      TensorLogEvent.FILE_MAPPED.log(log, path.getFileName());

      return segment;
    }
  }


  /**
   * Extrae el encabezado JSON de los Safetensors.
   * Los primeros 8 bytes indican el tamaño del JSON que contiene los metadatos.
   */
  public static String readHeader(MemorySegment modelSegment) {
    long headerSize = modelSegment.get(JAVA_LONG_LE, 0);


    TensorLogEvent.HEADER_READ.log(log, headerSize);

    byte[] headerBytes = modelSegment.asSlice(8, headerSize).toArray(ValueLayout.JAVA_BYTE);
    return new String(headerBytes, java.nio.charset.StandardCharsets.UTF_8);
  }


  public static Map<String, Map<String, Object>> parseMetadata(String jsonHeader) throws IOException {
    // Esto convierte el JSON en un Mapa de Mapas
    // Donde la clave es el nombre del tensor (ej: "model.embed_tokens.weight")
    return MAPPER.readValue(jsonHeader, new TypeReference<>() {});
  }


}
