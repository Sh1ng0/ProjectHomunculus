package org.homunculus.brain.internal.model;

import java.lang.foreign.MemorySegment;

/**
 * Representa un Tensor en memoria nativa (Off-Heap).
 * Al ser un value record, la JVM puede optimizar su paso por registro.
 */
public value record NativeTensor(
    MemorySegment segment,
    long[] shape,
    DataType type
) {
  public enum DataType {
    FLOAT32, FLOAT16, INT8
  }
}