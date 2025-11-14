(ns processor.register.core
  (:require
   [jsonista.core :as json]
   [processor.register.functions :as fun]
   [clojure.spec.alpha :as s]
   [common.util :as util]
   [clojure.tools.logging :as log]
   [common.specs :as spec])
  (:import
   (java.util Properties)
   (org.apache.kafka.streams KafkaStreams StreamsConfig Topology)
   (org.apache.kafka.streams.processor Processor ProcessorSupplier ProcessorContext To)))

(def props
  (doto (Properties.)
    (.put StreamsConfig/APPLICATION_ID_CONFIG "register-processor")
    (.put StreamsConfig/BOOTSTRAP_SERVERS_CONFIG "localhost:9092")
    (.put StreamsConfig/DEFAULT_KEY_SERDE_CLASS_CONFIG "org.apache.kafka.common.serialization.Serdes$StringSerde")
    (.put org.apache.kafka.streams.StreamsConfig/DEFAULT_VALUE_SERDE_CLASS_CONFIG "org.apache.kafka.common.serialization.Serdes$ByteArraySerde")))

(defn register-processor
  []
  (let [ctx (volatile! nil)]
    (proxy
      [Processor] []
      (init [^ProcessorContext context]
        (vreset! ctx context)
        (let [task-id (.taskId context)]
          (println "Processor init. task:" task-id)
          nil)
        nil)

      (process [key value]
               (let [context @ctx
                     topic          (.topic context)
                     msg            (json/read-value value json/keyword-keys-object-mapper)
                     problems       (:clojure.spec.alpha/problems (s/explain-data :cmd/command msg))
                     invalid-fields (vec (mapcat :in problems))
                     error-msg      (str "Invalid keys: " invalid-fields)
                     msg-with-errors (util/to-byte
                                      (assoc msg :errors [error-msg]
                                             :status "rejected"))]
                 (if (seq invalid-fields)
                   (do
                     (log/info error-msg)
                     (.forward context key msg-with-errors (To/child "command.out")))
                   (when (= (:status msg) "pending")
                     (case topic
                       "user.command"
                       (cond
                         (= "user-register" (:cmd-type msg))
                         (let [invalid-fields (fun/is-valid-user? msg)
                               errors (mapv #(str "invalid fields " %) invalid-fields)]
                           (if (seq invalid-fields)
                             (do
                               (log/info "command " (:id-cmd msg) " rejected")
                               (.forward context key (util/to-byte (assoc msg :errors errors :status "rejected")) (To/child "command.out")))
                             ()))

                         :else
                         nil)

                       (log/info "Topic non treated:" topic key value))))))

      (close []
        (prn "Terminating processor!")))))

(defn register-supplier []
  (reify ProcessorSupplier
    (get [_] (register-processor))))

(defn create-topology []
  (doto (Topology.)
    (.addSource "command.in"                                (into-array String ["user.command"]))
    (.addProcessor "register-processor" (register-supplier) (into-array String ["command.in"]))
    (.addSink "command.out" "user.command"                  (into-array String ["register-processor"]))))

(defn -main [& args]
  (System/setProperty "org.slf4j.simpleLogger.defaultLogLevel" "debug")
  (let [topology (create-topology)
        streamClient (KafkaStreams. topology props)
        latch (java.util.concurrent.CountDownLatch. 1)]
    (println (.describe topology))
    (.addShutdownHook
     (Runtime/getRuntime)
     (Thread.
      (fn []
        (.close streamClient)
        (.countDown latch))
      "streams-shutdown-hook"))
    
    (try
      (.start streamClient)
      (prn "cadastro core running")
      (.await latch)
      (catch Throwable e
        (prn "Error on Kafka Streams init:" (.getMessage e))
        (System/exit 1)))))