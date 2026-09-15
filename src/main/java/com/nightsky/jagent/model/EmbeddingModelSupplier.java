package com.nightsky.jagent.model;

import dev.langchain4j.model.embedding.EmbeddingModel;

import java.util.function.Supplier;

public interface EmbeddingModelSupplier extends Supplier<EmbeddingModel> {

    public EmbeddingModel get();

}
