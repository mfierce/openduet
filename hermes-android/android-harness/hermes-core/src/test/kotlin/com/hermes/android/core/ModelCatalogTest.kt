package com.hermes.android.core

import com.hermes.android.core.provider.ModelCatalog
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelCatalogTest {
    @Test
    fun parsesGeminiAndSkipsNonGenerativeModels() {
        val body = """{"models":[
            {"name":"models/gemini-2.5-flash","supportedGenerationMethods":["generateContent","countTokens"]},
            {"name":"models/text-embedding-004","supportedGenerationMethods":["embedContent"]}
        ]}"""
        assertEquals(listOf("gemini-2.5-flash"), ModelCatalog.parseModels(body, "gemini"))
    }

    @Test
    fun parsesOpenAiCompatibleData() {
        val body = """{"object":"list","data":[{"id":"gpt-4o"},{"id":"llama-3"}]}"""
        assertEquals(listOf("gpt-4o", "llama-3"), ModelCatalog.parseModels(body, "openai"))
    }

    @Test
    fun parsesOllamaTags() {
        val body = """{"models":[{"name":"llama3:8b"},{"name":"qwen2.5:7b"}]}"""
        assertEquals(listOf("llama3:8b", "qwen2.5:7b"), ModelCatalog.parseModels(body, "ollama"))
    }

    @Test
    fun returnsEmptyOnBadBody() {
        assertEquals(emptyList<String>(), ModelCatalog.parseModels("not json", "openai"))
        assertEquals(emptyList<String>(), ModelCatalog.parseModels("", "gemini"))
    }
}
