(ns api.handler.auth
  (:require
   [common.kafka.producer :as prod]
   [api.db :as db]
   [common.util :as util]
   [api.reponses :as responses]))

{:body-params {:name "Aislan"
               :email "aislan@jndmcd"}}

(defn register
  [{body :body-params}]
  (try
    (let [{:keys [name email password cpf role command]} body 
          id-cmd (random-uuid)
          command {:id-cmd id-cmd
                   :cmd-type "user-register"
                   :status "pending"
                   :user {:name name
                          :email email
                          :password password
                          :cpf cpf
                          :role role}
                   :ts-cmd (util/now-timestamp)}]
      (db/save-command command)
      (prod/write-to "user.command" cpf command)
      (responses/http-reponse-200 {:id-cmd id-cmd}))
    (catch Exception e
      (responses/http-reponse-400 {:response
                                   {:message "failure"
                                    :error e}}))))