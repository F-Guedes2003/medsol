(ns api.db
  (:require
   [persistency.connect :as database]))

(defn save-command 
  [{:keys [id-cmd cmd-type status ts-cmd]}] 
  (database/execute-prepared-stmt ["INSERT INTO commands (id_cmd, cmd_type, status, timestamp)
                                    VALUES (?, ?, ?, ?)" id-cmd cmd-type status ts-cmd]))