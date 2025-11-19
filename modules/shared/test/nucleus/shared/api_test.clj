(ns nucleus.shared.api-test
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.spec.alpha :as s]
            [nucleus.shared.api :as api]
            [nucleus.shared.spec :as spec])
  (:import [java.util UUID]))

(deftest make-create-todo-cmd-test
  (testing "Creates valid create-todo command"
    (let [cmd (api/make-create-todo-cmd "Buy groceries")]
      (is (s/valid? ::spec/command cmd))
      (is (= :create-todo (::spec/type cmd)))
      (is (= {:text "Buy groceries"} (::spec/payload cmd)))))

  (testing "Throws on empty string"
    (is (thrown? AssertionError
                 (api/make-create-todo-cmd "")))))

(deftest make-search-cmd-test
  (testing "Creates valid search command"
    (let [cmd (api/make-search-cmd "groceries")]
      (is (s/valid? ::spec/command cmd))
      (is (= :search (::spec/type cmd)))
      (is (= {:query "groceries"} (::spec/payload cmd)))))

  (testing "Throws on empty query"
    (is (thrown? AssertionError
                 (api/make-search-cmd "")))))

(deftest make-list-todos-cmd-test
  (testing "Creates valid list-todos command"
    (let [cmd (api/make-list-todos-cmd)]
      (is (s/valid? ::spec/command cmd))
      (is (= :list-todos (::spec/type cmd)))
      (is (= {} (::spec/payload cmd))))))

(deftest make-toggle-todo-cmd-test
  (testing "Creates valid toggle-todo command"
    (let [todo-id (UUID/randomUUID)
          cmd (api/make-toggle-todo-cmd todo-id)]
      (is (s/valid? ::spec/command cmd))
      (is (= :toggle-todo (::spec/type cmd)))
      (is (= {:id todo-id} (::spec/payload cmd)))))

  (testing "Throws on non-UUID"
    (is (thrown? AssertionError
                 (api/make-toggle-todo-cmd "not-a-uuid")))))

(deftest make-delete-todo-cmd-test
  (testing "Creates valid delete-todo command"
    (let [todo-id (UUID/randomUUID)
          cmd (api/make-delete-todo-cmd todo-id)]
      (is (s/valid? ::spec/command cmd))
      (is (= :delete-todo (::spec/type cmd)))
      (is (= {:id todo-id} (::spec/payload cmd)))))

  (testing "Throws on non-UUID"
    (is (thrown? AssertionError
                 (api/make-delete-todo-cmd "not-a-uuid")))))

(deftest command-round-trip-test
  (testing "All commands are valid according to spec"
    (let [todo-id (UUID/randomUUID)
          commands [(api/make-create-todo-cmd "Test")
                    (api/make-search-cmd "query")
                    (api/make-list-todos-cmd)
                    (api/make-toggle-todo-cmd todo-id)
                    (api/make-delete-todo-cmd todo-id)]]
      (doseq [cmd commands]
        (is (s/valid? ::spec/command cmd)
            (str "Command should be valid: " (s/explain-str ::spec/command cmd)))))))
