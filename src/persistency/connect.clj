(ns persistency.connect
  (:require 
   [next.jdbc :as jdbc]
   [next.jdbc.connection :as connection])
  (:import 
   [com.zaxxer.hikari HikariDataSource]))

(defonce datasource
  (connection/->pool HikariDataSource
                     {:dbtype "postgres" 
                      :dbname "devdb" 
                      :username "devuser" 
                      :password "devpass"
                      :host "localhost"
                      :port 5432
                      :ssl false
                      :dataSourceProperties {:socketTimeout 30}}))

(defn execute-prepared-stmt
  [statement]
  (with-open [con (jdbc/get-connection datasource {:auto-commit true})]
    (jdbc/execute! con statement)))