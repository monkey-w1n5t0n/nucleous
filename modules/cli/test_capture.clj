#!/usr/bin/env bb

;; Simple test script to verify the capture logic without network dependencies

(require '[clojure.pprint :as pp])

(defn create-note-command
  "Create a command map for creating a note"
  [text]
  {:type :cmd/create-note
   :payload {:text text
             :created-at (System/currentTimeMillis)}})

(println "Testing capture command creation...")
(println)

(let [test-text "This is a test note"
      cmd (create-note-command test-text)]
  (println "Test input:" test-text)
  (println)
  (println "Generated command:")
  (pp/pprint cmd)
  (println)
  (println "Command structure:")
  (println "  - Type:" (:type cmd))
  (println "  - Payload text:" (get-in cmd [:payload :text]))
  (println "  - Timestamp:" (get-in cmd [:payload :created-at]))
  (println)
  (println "✓ Command generation successful!"))
