(ns nucleus.shared.transport-test
  (:require [clojure.test :refer [deftest is testing]]
            [nucleus.shared.transport :as transport]
            [nucleus.shared.spec :as spec])
  (:import [java.util UUID]
           [java.time Instant]))

(deftest encode-decode-test
  (testing "Basic encode/decode round-trip"
    (let [data {:foo "bar" :baz 123}
          encoded (transport/encode data)
          decoded (transport/decode encoded)]
      (is (bytes? encoded))
      (is (= data decoded))))

  (testing "Encode/decode with UUID"
    (let [uuid (UUID/randomUUID)
          data {:id uuid :value "test"}
          encoded (transport/encode data)
          decoded (transport/decode encoded)]
      (is (= data decoded))
      (is (instance? UUID (:id decoded)))))

  (testing "Encode/decode with Instant"
    (let [instant (Instant/now)
          data {:timestamp instant :value "test"}
          encoded (transport/encode data)
          decoded (transport/decode encoded)]
      (is (= data decoded))
      (is (instance? Instant (:timestamp decoded)))))

  (testing "Encode/decode with both UUID and Instant"
    (let [uuid (UUID/randomUUID)
          instant (Instant/now)
          data {:id uuid :created-at instant :text "hello"}
          encoded (transport/encode data)
          decoded (transport/decode encoded)]
      (is (= data decoded))
      (is (instance? UUID (:id decoded)))
      (is (instance? Instant (:created-at decoded))))))

(deftest decode-with-spec-validation-test
  (testing "Valid data passes spec validation"
    (let [cmd {::spec/type :create-todo
               ::spec/payload {:text "Test todo"}}
          encoded (transport/encode cmd)
          decoded (transport/decode encoded {:spec ::spec/command})]
      (is (= cmd decoded))))

  (testing "Invalid data fails spec validation"
    (let [invalid-cmd {:wrong-key "value"}
          encoded (transport/encode invalid-cmd)]
      (is (thrown-with-msg?
           clojure.lang.ExceptionInfo
           #"Decoded data does not match spec"
           (transport/decode encoded {:spec ::spec/command})))))

  (testing "Spec validation error contains useful info"
    (let [invalid-cmd {:wrong-key "value"}
          encoded (transport/encode invalid-cmd)]
      (try
        (transport/decode encoded {:spec ::spec/command})
        (is false "Should have thrown exception")
        (catch clojure.lang.ExceptionInfo e
          (let [data (ex-data e)]
            (is (= :validation-error (:type data)))
            (is (= ::spec/command (:spec data)))
            (is (contains? data :explain))))))))
