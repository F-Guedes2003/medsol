(ns common.util
  (:require
   [jsonista.core :as json]
   [clojure.string :as str])
  (:import 
   [java.time ZonedDateTime]
   [java.time.format DateTimeFormatter]))

(def +data+ (json/write-value-as-string {:foo "bar"}))

(def json->map
  (json/read-value +data+ (json/object-mapper {:decode-key-fn true})))

(defn now-timestamp
  []
  (.format (ZonedDateTime/now) DateTimeFormatter/ISO_OFFSET_DATE_TIME))

(defn str->timestamp
  [str-timestamp]
  (ZonedDateTime/parse str-timestamp DateTimeFormatter/ISO_OFFSET_DATE_TIME))

(defn to-snake-case
  [word]
  (if (contains? "-" word)
    (str/replace word "-" "_")
    word))

(defn to-byte
  [data]
  (json/write-value-as-bytes data))