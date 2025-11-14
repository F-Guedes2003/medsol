(ns common.kafka.producer
  (:require
   [jsonista.core :as json])
  (:import 
   [org.apache.kafka.clients.producer KafkaProducer]
   [java.util Properties]
   [org.apache.kafka.common.serialization Serializer StringSerializer Deserializer Serde]
   [org.apache.kafka.clients.producer ProducerRecord]))

(def props 
  (doto (Properties.)
    (.put "bootstrap.servers" "localhost:9092")
    (.put "acks" "all")
    (.put "retries" "0")))

(defrecord jsonSerializer []
  Serializer
  
  (close [_])

  (configure [_ _ _])
  
  (serialize [_ _ data] 
    (when data
      (json/write-value-as-bytes data))))

(defrecord jsonDeserializer []
  Deserializer
  (configure [_ _ _])
  (deserialize [_ _ bytes]
    (when bytes
      (json/read-value bytes)))
  (close [_]))

(defrecord jsonSerde []
  Serde
  (serializer [_] (->jsonSerializer))
  (deserializer [_] (->jsonDeserializer))
  (configure [_ _ _])
  (close [_]))

(def producer
  (KafkaProducer. props (StringSerializer.) (->jsonSerializer)))


(defn write-to
  ([topic message]
   (.send producer (ProducerRecord. topic message)))
  ([topic key message]
   (.send producer (ProducerRecord. topic key message))))