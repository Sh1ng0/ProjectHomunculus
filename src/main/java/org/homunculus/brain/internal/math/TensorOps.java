package org.homunculus.brain.internal.math;

import org.homunculus.brain.internal.observability.TensorLogEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.VectorSpecies;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;

public final class TensorOps {

  private static final Logger log = LoggerFactory.getLogger(TensorOps.class);
  private static final VectorSpecies<Float> SPECIES = FloatVector.SPECIES_PREFERRED;

  private TensorOps() {}

  public static void rmsNorm(MemorySegment input, MemorySegment output, float weight) {
    long startTime = System.nanoTime();

    // Observabilidad: Inicio de cálculo vectorial
    TensorLogEvent.VECTOR_OP_START.log(log, "RMSNorm", input.byteSize());

    int i = 0;
    int upperBound = SPECIES.loopBound((int) input.byteSize() / Float.BYTES);

    for (; i < upperBound; i += SPECIES.length()) {
      var va = FloatVector.fromMemorySegment(SPECIES, input, (long) i * Float.BYTES, java.nio.ByteOrder.nativeOrder());
      var vr = va.mul(weight);
      vr.intoMemorySegment(output, (long) i * Float.BYTES, java.nio.ByteOrder.nativeOrder());
    }

    // Limpieza escalar
    for (; i < input.byteSize() / Float.BYTES; i++) {
      float val = input.getAtIndex(ValueLayout.JAVA_FLOAT, i);
      output.setAtIndex(ValueLayout.JAVA_FLOAT, i, val * weight);
    }

    // Observabilidad: Tiempo final de ejecución
    TensorLogEvent.VECTOR_OP_END.log(log, "RMSNorm", System.nanoTime() - startTime);
  }
}