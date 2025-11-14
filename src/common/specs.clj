(ns common.specs
  (:require 
   [clojure.spec.alpha :as s]
   [common.const :as const]))

(def email-regex #"^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,63}$")

(def uuid-regex
  #"(?i)^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")

(def timestamp-regex
  #"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?[+-]\d{2}:\d{2}")

(s/def :register/name string?)

(s/def :register/email (s/and string? #(re-matches email-regex %)))

(s/def :register/password string?)

(s/def :register/cpf string?)

(s/def :register/role (s/and string? #(contains? const/ROLES %)))

(s/def :register/user (s/keys :req-un [:register/name 
                                       :register/email 
                                       :register/password 
                                       :register/cpf
                                       :register/role]))

(s/def :cmd/id-cmd (s/and string? #(re-matches uuid-regex %)))

(s/def :cmd/cmd-type string?)

(s/def :cmd/status #(contains? #{"pending" "rejected" "executed"} %))

(s/def :cmd/ts-cmd #(re-matches timestamp-regex %))

(s/def :cmd/command (s/keys :req-un [:cmd/id-cmd 
                                     :cmd/cmd-type 
                                     :cmd/status 
                                     :cmd/ts-cmd]))