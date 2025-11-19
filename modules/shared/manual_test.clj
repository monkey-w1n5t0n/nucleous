(ns manual-test
  "Manual test script to verify shared module implementations without network access"
  (:require [nucleus.shared.spec :as spec]
            [clojure.spec.alpha :as s]))

(println "=== Manual Testing Script ===")
(println)

;; Test 1: Verify specs are loaded
(println "Test 1: Verifying specs are defined...")
(assert (s/get-spec ::spec/id) "::spec/id should be defined")
(assert (s/get-spec ::spec/timestamp) "::spec/timestamp should be defined")
(assert (s/get-spec ::spec/non-empty-string) "::spec/non-empty-string should be defined")
(assert (s/get-spec ::spec/todo) "::spec/todo should be defined")
(assert (s/get-spec ::spec/file) "::spec/file should be defined")
(assert (s/get-spec ::spec/command) "::spec/command should be defined")
(assert (s/get-spec ::spec/event) "::spec/event should be defined")
(println "✓ All specs are defined correctly")
(println)

;; Test 2: Verify spec validation
(println "Test 2: Verifying spec validation...")
(def valid-uuid (java.util.UUID/randomUUID))
(assert (s/valid? ::spec/id valid-uuid) "UUID should be valid ::spec/id")
(assert (not (s/valid? ::spec/id "not-a-uuid")) "String should not be valid ::spec/id")
(assert (s/valid? ::spec/timestamp 123456789) "Integer should be valid ::spec/timestamp")
(assert (s/valid? ::spec/non-empty-string "hello") "Non-empty string should be valid")
(assert (not (s/valid? ::spec/non-empty-string "")) "Empty string should not be valid")
(println "✓ Spec validation works correctly")
(println)

;; Test 3: Verify command spec
(println "Test 3: Verifying command spec...")
(def valid-cmd {::spec/type :create-todo
                ::spec/payload {:text "Test todo"}})
(assert (s/valid? ::spec/command valid-cmd) "Valid command should pass spec")
(def invalid-cmd {:wrong-key "value"})
(assert (not (s/valid? ::spec/command invalid-cmd)) "Invalid command should fail spec")
(println "✓ Command spec validation works correctly")
(println)

;; Test 4: Verify todo spec
(println "Test 4: Verifying todo spec...")
(def valid-todo {:todo/id (java.util.UUID/randomUUID)
                 :todo/text "Buy groceries"
                 :todo/done? false
                 :todo/created-at 1234567890})
(assert (s/valid? ::spec/todo valid-todo) "Valid todo should pass spec")
(println "✓ Todo spec validation works correctly")
(println)

(println "=== All manual tests passed! ===")
(System/exit 0)
