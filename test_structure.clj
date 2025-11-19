#!/usr/bin/env clojure

(require '[nucleus.shared.spec :as spec]
         '[clojure.spec.alpha :as s])

(println "\n========================================")
(println "Project Nucleus - Structure Verification")
(println "========================================\n")

;; Test 1: Primitive specs
(println "Testing primitive specs...")
(let [test-id (random-uuid)
      test-timestamp (System/currentTimeMillis)
      test-string "hello"]
  (assert (s/valid? ::spec/id test-id) "UUID spec failed")
  (assert (s/valid? ::spec/timestamp test-timestamp) "Timestamp spec failed")
  (assert (s/valid? ::spec/non-empty-string test-string) "Non-empty string spec failed")
  (assert (not (s/valid? ::spec/non-empty-string "")) "Empty string should fail")
  (println "✓ Primitive specs working"))

;; Test 2: Todo entity
(println "\nTesting Todo entity...")
(let [todo {:todo/id (random-uuid)
            :todo/text "Implement Project Nucleus"
            :todo/done? false
            :todo/created-at (System/currentTimeMillis)}]
  (assert (s/valid? ::spec/todo todo)
          (str "Todo spec failed: " (s/explain-str ::spec/todo todo)))
  (println "✓ Todo entity spec working")
  (println "  Sample todo:" todo))

;; Test 3: File entity
(println "\nTesting File entity...")
(let [file {:file/hash "sha256:abc123"
            :file/path "/home/user/document.txt"
            :file/tags ["important" "work"]}]
  (assert (s/valid? ::spec/file file)
          (str "File spec failed: " (s/explain-str ::spec/file file)))
  (println "✓ File entity spec working")
  (println "  Sample file:" file))

;; Test 4: Command protocol
(println "\nTesting Command protocol...")
(let [command {::spec/type :create-todo
               ::spec/payload {:text "New task"}}]
  (assert (s/valid? ::spec/command command)
          (str "Command spec failed: " (s/explain-str ::spec/command command)))
  (println "✓ Command protocol spec working")
  (println "  Sample command:" command))

;; Test 5: Event protocol
(println "\nTesting Event protocol...")
(let [event {::spec/tx-data [[:db/add 1 :todo/text "New task"]]}]
  (assert (s/valid? ::spec/event event)
          (str "Event spec failed: " (s/explain-str ::spec/event event)))
  (println "✓ Event protocol spec working")
  (println "  Sample event:" event))

(println "\n========================================")
(println "✅ All verifications passed!")
(println "Project Nucleus is ready for development")
(println "========================================\n")

(System/exit 0)
