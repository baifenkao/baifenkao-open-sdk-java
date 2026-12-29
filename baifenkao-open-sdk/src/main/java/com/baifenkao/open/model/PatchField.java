package com.baifenkao.open.model;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.io.IOException;
import java.util.Objects;

/**
 * A request property that can be omitted, explicitly cleared, or set to a value.
 * The SDK applies Jackson's NON_EMPTY inclusion to these properties. With a
 * separate mapper, apply {@code @JsonInclude(NON_EMPTY)} to each patch property.
 */
@JsonSerialize(using = PatchField.Serializer.class)
public final class PatchField<T> {
    private final boolean omitted;
    private final T value;

    private PatchField(boolean omitted, T value) {
        this.omitted = omitted;
        this.value = value;
    }

    public static <T> PatchField<T> omitted() {
        return new PatchField<>(true, null);
    }

    public static <T> PatchField<T> cleared() {
        return new PatchField<>(false, null);
    }

    public static <T> PatchField<T> of(T value) {
        return new PatchField<>(false, Objects.requireNonNull(value, "value"));
    }

    public boolean isOmitted() {
        return omitted;
    }

    public boolean isCleared() {
        return !omitted && value == null;
    }

    public boolean isPresent() {
        return value != null;
    }

    public T getValue() {
        return value;
    }

    public static final class Serializer extends JsonSerializer<PatchField<?>> {
        @Override
        public boolean isEmpty(SerializerProvider provider, PatchField<?> field) {
            return field.isOmitted();
        }

        @Override
        public void serialize(PatchField<?> field, JsonGenerator generator,
                              SerializerProvider provider) throws IOException {
            provider.defaultSerializeValue(field.getValue(), generator);
        }
    }
}
