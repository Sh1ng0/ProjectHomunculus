package org.homunculus.brain.api;




import io.soabase.recordbuilder.core.RecordBuilder;

@RecordBuilder
public value record ModelConfig(
    int vocabSize,      // 32064 para Phi-3.5
    int hiddenSize,     // 3072 (dimensión del modelo)
    int intermediateSize, // 8192 (dimensión de la capa MLP)
    int numLayers,      // 32 capas
    int numHeads,       // 32 cabezas de atención
    int numKeyValueHeads, // 8 (para Grouped Query Attention)
    float rmsNormEps,   // 1e-5 (precisión para normalización)
    int maxPositionEmbeddings // 131072 (contexto masivo)
) implements ModelConfigBuilder.With {

  /**
   * Configuración predeterminada para Phi-3.5 Mini.
   */
  public static final ModelConfig PHI_3_5_MINI = new ModelConfig(
      32064, 3072, 8192, 32, 32, 8, 1e-5f, 131072
  );
}