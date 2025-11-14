(defproject medsol "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [org.slf4j/slf4j-simple "2.0.13"]
                 [metosin/reitit "0.9.2"]
                 [ring/ring-jetty-adapter "1.15.3"]
                 [com.github.seancorfield/next.jdbc "1.3.1070"]
                 [org.postgresql/postgresql "42.7.4"]
                 [com.zaxxer/HikariCP "6.2.1"]
                 [metosin/jsonista "0.3.13"]
                 [metosin/muuntaja "0.6.11"]
                 [clojure.java-time "1.4.3"]
                 [org.apache.kafka/kafka-clients "2.8.2"]
                 [org.apache.kafka/kafka-streams "2.8.2"]
                 [org.clojure/tools.logging "1.3.0"]
                 [org.clojure/clojure "1.12.0"]]
  :main ^:skip-aot processor.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true" "-Dclojure.tools.logging.factory=clojure.tools.logging.impl/slf4j-factory"]}
             :api {:main api.server}
             :core {:main processor.core}
             :cadastro {:main processor.register.core}})
