package org.homunculus.brain.internal.observability;



import org.homunculus.shared.observability.Loggable;

/**
 * Eventos de log para el ciclo de vida de tensores y operaciones nativas.
 * Mantiene el rastreo del determinismo absoluto en memoria off-heap.
 */
public enum TensorLogEvent implements Loggable {

  FILE_MAPPED(LogLevel.INFO, "Archivo de modelo mapeado exitosamente: {}"),
  HEADER_READ(LogLevel.DEBUG, "Metadata del modelo extraída. Tamaño JSON: {} bytes"),
  TENSOR_SLICED(LogLevel.DEBUG, "Tensor instanciado: [{}] con forma {} y tipo {}"),
  VECTOR_OP_START(LogLevel.DEBUG, "Iniciando operación SIMD: {} en segmento de {} bytes"),
  VECTOR_OP_END(LogLevel.INFO, "Operación SIMD {} completada en {} ns"),
  ERROR_NATIVE_ACCESS(LogLevel.ERROR, "Fallo crítico en acceso a memoria nativa: {}");

  private final LogLevel level;
  private final String messageTemplate;

  TensorLogEvent(LogLevel level, String messageTemplate) {
    this.level = level;
    this.messageTemplate = messageTemplate;
  }

  @Override
  public LogLevel getLevel() {
    return level;
  }

  @Override
  public String getMessageTemplate() {
    return messageTemplate;
  }
}