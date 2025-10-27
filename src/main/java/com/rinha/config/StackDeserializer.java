package com.rinha.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

public class StackDeserializer extends JsonDeserializer<String[]> {

    @Override
    public String[] deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);

        // Se é null, retorna null
        if (node.isNull()) {
            return null;
        }

        // Se é um array, processa normalmente
        if (node.isArray()) {
            String[] result = new String[node.size()];
            for (int i = 0; i < node.size(); i++) {
                JsonNode element = node.get(i);
                if (element.isTextual()) {
                    result[i] = element.asText();
                } else {
                    // Elemento do array não é string - retorna array vazio para forçar erro 400
                    return new String[0];
                }
            }
            return result;
        }

        // Se é uma string (formato inválido como "string"), retorna array vazio
        // Isso vai fazer a validação falhar e retornar 400
        return new String[0];
    }
}
