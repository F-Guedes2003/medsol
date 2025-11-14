(ns processor.register.functions
  (:require 
   [clojure.spec.alpha :as s]
   [common.specs :as spec]))

(defn is-valid-user?
  [{:keys [user] :as msg}]
  (let [problems (:clojure.spec.alpha/problems (s/explain-data :register/user user))
        wrong-keys (vec (mapcat :in problems))]
    (mapv name wrong-keys)))