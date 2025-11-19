(ns nucleus.shared.auth-test
  (:require [clojure.test :refer [deftest is testing use-fixtures]]
            [nucleus.shared.auth :as auth])
  (:import [java.io File]))

(def test-token-dir "/tmp/nucleus-test")
(def test-token-file (str test-token-dir "/token"))

(defn with-test-token-dir [f]
  "Fixture to use a test token directory instead of ~/.nucleus"
  (with-redefs [nucleus.shared.auth/token-dir test-token-dir
                nucleus.shared.auth/token-file test-token-file]
    ;; Clean up before test
    (let [file (File. test-token-file)
          dir (File. test-token-dir)]
      (when (.exists file)
        (.delete file))
      (when (.exists dir)
        (.delete dir)))
    ;; Run test
    (f)
    ;; Clean up after test
    (let [file (File. test-token-file)
          dir (File. test-token-dir)]
      (when (.exists file)
        (.delete file))
      (when (.exists dir)
        (.delete dir)))))

(use-fixtures :each with-test-token-dir)

(deftest generate-token-test
  (testing "Generates a token and writes to file"
    (let [token (auth/generate-token!)]
      (is (string? token))
      (is (= 64 (count token))) ;; 32 bytes = 64 hex chars
      (is (.exists (File. test-token-file)))))

  (testing "Does not overwrite existing token"
    (let [token1 (auth/generate-token!)
          token2 (auth/generate-token!)]
      (is (= token1 token2)))))

(deftest load-token-test
  (testing "Returns nil when token file doesn't exist"
    (is (nil? (auth/load-token))))

  (testing "Loads token from file"
    (let [generated-token (auth/generate-token!)
          loaded-token (auth/load-token)]
      (is (= generated-token loaded-token)))))

(deftest verify-token-test
  (testing "Returns false when no token exists"
    (is (false? (auth/verify-token "some-token"))))

  (testing "Returns true for matching token"
    (let [token (auth/generate-token!)]
      (is (true? (auth/verify-token token)))))

  (testing "Returns false for non-matching token"
    (auth/generate-token!)
    (is (false? (auth/verify-token "wrong-token")))))
