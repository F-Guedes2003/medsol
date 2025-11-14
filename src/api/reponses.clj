(ns api.reponses)

(defn http-reponse-200
  [body]
  {:status 200 :body body})

(defn http-reponse-400
  [body]
  {:status 400 :body body})