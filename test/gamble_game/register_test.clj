(ns gamble-game.register-test
  (:require [clojure.test :refer :all]
            [processor.core :refer :all]
            [clojure.spec.alpha :as s]
            [common.specs]
            [processor.register.functions :as fun]))

(def std-msg
  {:id-cmd "1"
   :cmd-type "user-register"
   :status "pending"
   :ts-cmd "2025-11-09T14:38:00-03:00"})

(deftest is-valid-user?-test
  (testing "nil params"
    (let [msg (assoc std-msg :user {:name "Phil" :email "phil@test.com" :cpf "12345678901"})]
      (with-redefs [clojure.spec.alpha/explain-data
                    (fn [_ _]
                      {:clojure.spec.alpha/problems
                       [{:in [:password]}
                        {:in [:role]}]})]
        (is (= (fun/is-valid-user? msg) ["password" "role"])))
      
      (with-redefs [clojure.spec.alpha/explain-data
                    (fn [_ _]
                      {:clojure.spec.alpha/problems
                       [{:in [:password]} 
                        {:in [:email]}
                        {:in [:role]}]})]
        (is (= (fun/is-valid-user? (dissoc msg :email)) ["password" "email" "role"])))))
  
  (testing "all fields are okay"
    (let [msg (assoc std-msg :user {:name "Phil" :password "blablaba" :email "phil@test.com" :cpf "12345678901"})]
      (is (= (fun/is-valid-user? msg) [])))))

