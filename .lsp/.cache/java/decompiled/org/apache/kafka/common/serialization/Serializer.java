/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.io.Closeable
 *  java.lang.Object
 *  java.lang.String
 *  java.util.Map
 *  org.apache.kafka.common.header.Headers
 */
package org.apache.kafka.common.serialization;

import java.io.Closeable;
import java.util.Map;
import org.apache.kafka.common.header.Headers;

public interface Serializer<T>
extends Closeable {
    default public void configure(Map<String, ?> configs, boolean isKey) {
    }

    public byte[] serialize(String var1, T var2);

    default public byte[] serialize(String topic, Headers headers, T data) {
        return this.serialize(topic, data);
    }

    default public void close() {
    }
}
