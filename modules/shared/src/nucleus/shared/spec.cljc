(ns nucleus.shared.spec
  (:require [clojure.spec.alpha :as s]))

;; ============================================================================
;; Primitives
;; ============================================================================

(s/def ::id uuid?)

(s/def ::timestamp int?)

(s/def ::non-empty-string
  (s/and string? (complement empty?)))

;; ============================================================================
;; Todo Entity
;; ============================================================================

(s/def :todo/id ::id)

(s/def :todo/text ::non-empty-string)

(s/def :todo/done? boolean?)

(s/def :todo/created-at ::timestamp)

(s/def ::todo
  (s/keys :req [:todo/id
                :todo/text
                :todo/done?
                :todo/created-at]))

;; ============================================================================
;; File Entity
;; ============================================================================

(s/def :file/hash ::non-empty-string)

(s/def :file/path ::non-empty-string)

(s/def :file/tags
  (s/coll-of ::non-empty-string :kind vector?))

(s/def ::file
  (s/keys :req [:file/hash
                :file/path
                :file/tags]))

;; ============================================================================
;; Protocol: Commands and Events
;; ============================================================================

(s/def ::type keyword?)

(s/def ::payload map?)

(s/def ::command
  (s/keys :req [::type ::payload]))

(s/def ::tx-data vector?)

(s/def ::event
  (s/keys :req [::tx-data]))
