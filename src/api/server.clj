(ns api.server
  (:require [reitit.ring :as ring]
            [ring.adapter.jetty :refer [run-jetty]]
            [api.handler.auth :as auth]
            [reitit.ring.coercion :as rrc]
            [reitit.coercion.spec :as rcs]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [muuntaja.core :as m]
            [api.handler.test :refer [test-handler]]))

(def port 3000)

(def router
  (ring/router
   [["/test" {:get test-handler}]
    ["/auth"
     ["/register" {:post auth/register}]]]
   {:data {:muuntaja m/instance
           :coercion rcs/coercion
           :middleware [muuntaja/format-middleware
                        rrc/coerce-exceptions-middleware
                        rrc/coerce-request-middleware
                        rrc/coerce-response-middleware]}}))

(def app
  (ring/ring-handler router))

(defn -main
  [] 
  ((println "server running on port" port)
   (run-jetty app {:port port})))