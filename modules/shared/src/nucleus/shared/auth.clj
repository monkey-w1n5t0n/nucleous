(ns nucleus.shared.auth
  "Authentication token management for Nucleus.
   Tokens are stored in ~/.nucleus/token"
  (:require [buddy.core.codecs :as codecs]
            [buddy.core.nonce :as nonce])
  (:import [java.io File]))

;; ============================================================================
;; Configuration
;; ============================================================================

(def ^:private token-dir
  (str (System/getProperty "user.home") "/.nucleus"))

(def ^:private token-file
  (str token-dir "/token"))

;; ============================================================================
;; Token Generation
;; ============================================================================

(defn- ensure-token-dir!
  "Ensures the ~/.nucleus directory exists."
  []
  (let [dir (File. token-dir)]
    (when-not (.exists dir)
      (.mkdirs dir))))

(defn generate-token!
  "Generates a random token and writes it to ~/.nucleus/token.
   If the token file already exists, does not overwrite it.
   Returns the token as a hex string."
  []
  (ensure-token-dir!)
  (let [file (File. token-file)]
    (if (.exists file)
      (slurp token-file)
      (let [random-bytes (nonce/random-bytes 32)
            token (codecs/bytes->hex random-bytes)]
        (spit token-file token)
        token))))

;; ============================================================================
;; Token Loading
;; ============================================================================

(defn load-token
  "Reads the token from ~/.nucleus/token.
   Returns nil if the file does not exist."
  []
  (let [file (File. token-file)]
    (when (.exists file)
      (slurp token-file))))

;; ============================================================================
;; Token Verification
;; ============================================================================

(defn verify-token
  "Compares the given-token against the stored token.
   Returns true if they match, false otherwise."
  [given-token]
  (when-let [stored-token (load-token)]
    (= given-token stored-token)))
