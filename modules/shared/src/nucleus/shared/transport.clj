(ns nucleus.shared.transport
  "Transit encoding/decoding with custom handlers for UUID and Instant."
  (:require [cognitect.transit :as transit]
            [clojure.spec.alpha :as s])
  (:import [java.io ByteArrayInputStream ByteArrayOutputStream]
           [java.util UUID]
           [java.time Instant]))

;; ============================================================================
;; Custom Transit Handlers
;; ============================================================================

(def uuid-write-handler
  (transit/write-handler
   (constantly "uuid")
   (fn [^UUID uuid] (.toString uuid))))

(def uuid-read-handler
  (transit/read-handler
   (fn [s] (UUID/fromString s))))

(def instant-write-handler
  (transit/write-handler
   (constantly "instant")
   (fn [^Instant instant] (.toString instant))))

(def instant-read-handler
  (transit/read-handler
   (fn [s] (Instant/parse s))))

(def write-handlers
  {UUID uuid-write-handler
   Instant instant-write-handler})

(def read-handlers
  {"uuid" uuid-read-handler
   "instant" instant-read-handler})

;; ============================================================================
;; Encoding/Decoding
;; ============================================================================

(defn encode
  "Encodes data to Transit format (msgpack) with custom UUID and Instant handlers.
   Returns a byte array."
  [data]
  (let [out (ByteArrayOutputStream.)]
    (let [writer (transit/writer out :msgpack {:handlers write-handlers})]
      (transit/write writer data))
    (.toByteArray out)))

(defn decode
  "Decodes Transit format (msgpack) data with custom UUID and Instant handlers.

   Options:
   - :spec - Optional clojure.spec to validate decoded data against.
             If validation fails, throws ex-info with :type :validation-error."
  ([data]
   (decode data nil))
  ([data {:keys [spec]}]
   (let [in (ByteArrayInputStream. data)
         reader (transit/reader in :msgpack {:handlers read-handlers})
         decoded (transit/read reader)]
     (when spec
       (when-not (s/valid? spec decoded)
         (throw (ex-info "Decoded data does not match spec"
                         {:type :validation-error
                          :spec spec
                          :data decoded
                          :explain (s/explain-str spec decoded)}))))
     decoded)))
