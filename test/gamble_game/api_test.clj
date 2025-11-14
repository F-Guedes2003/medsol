(ns gamble-game.api-test
  (:require [clojure.test :refer :all]
            [processor.core :refer :all]
            [api.reponses :as response]
            [api.handler.auth :as auth]
            [api.db :as db]
            [common.kafka.producer :as prod]))


(deftest user-register-test
  (let [fixed-uuid (java.util.UUID/fromString "123e4567-e89b-12d3-a456-426614174000")]
    (with-redefs [random-uuid (fn [] fixed-uuid)
                  db/save-command (fn [_] nil)
                  prod/write-to (fn [_ _ _] nil)] ; evita Kafka real
      (testing "successful request"
        (is (= (auth/register {:body-params {:name "Fhelippe"
                                             :email "fhelippe@gmail.com"
                                             :cpf "2545"}})
               (response/http-reponse-200 {:id-cmd fixed-uuid})))
        (is (= (auth/register {:body-params {:name "Fhelippe"
                                             :email ""
                                             :cpf "2545"}})
               (response/http-reponse-200 {:id-cmd fixed-uuid})))
        (is (= (auth/register {:body-params {:name "Fhelippe"
                                             :cpf "2545"}})
               (response/http-reponse-200 {:id-cmd fixed-uuid})))
        (is (= (auth/register {:body-params {:email "fhelippe@gmail.com"
                                             :cpf "2545"}})
               (response/http-reponse-200 {:id-cmd fixed-uuid})))
        (is (= (auth/register {:body-params {:name "Fhelippe"
                                             :email "fhelippe@gmail.com"}})
               (response/http-reponse-200 {:id-cmd fixed-uuid})))))))

