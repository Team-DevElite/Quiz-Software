package com.DevElite.Quiz.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.IntegerSchema;

/** Corrects generated review schemas without changing Jackson or Bean Validation behavior. */
@Configuration(proxyBeanMethods = false)
public class ReviewOpenApiConfiguration {

    /** Keeps custom-deserialized ratings numeric and reflects the DTOs' nonblank constraints. */
    @Bean
    public OpenApiCustomizer reviewRequestSchemas() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) return;
            for (String name : new String[] {"CreateReviewDto", "UpdateReviewDto"}) {
                Schema<?> schema = openApi.getComponents().getSchemas().get(name);
                if (schema == null || schema.getProperties() == null) continue;
                // Custom JsonDeserializer inference can override @Schema(type = "integer").
                var rating = schema.getProperties().get("rating");
                if (rating != null) {
                    var integerRating = new IntegerSchema();
                    integerRating.setFormat("int32");
                    integerRating.setDescription(rating.getDescription());
                    integerRating.setExample(rating.getExample());
                    integerRating.setMinimum(rating.getMinimum());
                    integerRating.setMaximum(rating.getMaximum());
                    schema.addProperty("rating", integerRating);
                }
                // @Size(max = ...) defaults min to zero; @NotBlank also requires nonempty text.
                for (String field : new String[] {"nickname", "comment"}) {
                    var text = schema.getProperties().get(field);
                    if (text != null) text.setMinLength(1);
                }
            }
        };
    }
}
