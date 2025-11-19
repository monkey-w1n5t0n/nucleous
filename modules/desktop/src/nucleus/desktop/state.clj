(ns nucleus.desktop.state
  "State management for the Desktop UI.
   The UI is a recursive function of the Database."
  (:require [datascript.core :as d]
            [clojure.spec.alpha :as s]
            [nucleus.shared.spec :as spec]))

;; ============================================================================
;; Schema Definition
;; ============================================================================

(def schema
  "Datascript schema defining the UI structure and entities."
  {;; UI component attributes
   :ui/type          {:db/cardinality :db.cardinality/one}
   :ui/text          {:db/cardinality :db.cardinality/one}
   :ui/children      {:db/cardinality :db.cardinality/many
                      :db/valueType   :db.type/ref}
   :ui/style         {:db/cardinality :db.cardinality/one}
   :ui/on-click      {:db/cardinality :db.cardinality/one}

   ;; Todo entity attributes
   :todo/id          {:db/unique :db.unique/identity}
   :todo/text        {:db/cardinality :db.cardinality/one}
   :todo/done?       {:db/cardinality :db.cardinality/one}
   :todo/created-at  {:db/cardinality :db.cardinality/one}

   ;; File entity attributes
   :file/hash        {:db/unique :db.unique/identity}
   :file/path        {:db/cardinality :db.cardinality/one}
   :file/tags        {:db/cardinality :db.cardinality/many}})

;; ============================================================================
;; Global State
;; ============================================================================

(defonce app-state
  "Global atom holding the Datascript DB.
   This is the single source of truth for the entire UI."
  (atom (d/empty-db schema)))

;; ============================================================================
;; State Management Functions
;; ============================================================================

(defn apply-tx!
  "Applies transaction data received from the Kernel to the app-state.
   Validates the tx-data against spec before applying.

   Args:
     tx-data: Vector of Datascript transaction data

   Returns:
     The transaction report from Datascript, or nil if validation fails."
  [tx-data]
  (if (s/valid? ::spec/tx-data tx-data)
    (let [report (d/transact! (d/conn @app-state) tx-data)]
      (reset! app-state (:db-after report))
      report)
    (do
      (println "ERROR: Invalid tx-data received:"
               (s/explain-str ::spec/tx-data tx-data))
      nil)))

(defn get-all-entities
  "Returns all entities of a given type from the database.

   Args:
     entity-type: Keyword representing the entity type (e.g., :todo, :file)

   Returns:
     Vector of entity maps."
  [entity-type]
  (let [attr (keyword (name entity-type) "id")
        query `[:find [(pull ?e [*]) ...]
                :where [?e ~attr]]]
    (d/q query @app-state)))

(defn get-entity-by-id
  "Retrieves a specific entity by its ID attribute.

   Args:
     id-attr: The ID attribute (e.g., :todo/id)
     id-value: The value of the ID

   Returns:
     Entity map or nil if not found."
  [id-attr id-value]
  (let [query `[:find (pull ?e [*]) .
                :where [?e ~id-attr ~id-value]]]
    (d/q query @app-state)))

(defn get-ui-root
  "Returns the root UI component from the database.
   The root component should have :ui/type and may have :ui/children.

   Returns:
     Entity map of the root UI component, or nil if not found."
  []
  (let [query '[:find (pull ?e [* {:ui/children ...}]) .
                :where
                [?e :ui/type :root]]]
    (d/q query @app-state)))

(defn reset-state!
  "Resets the app-state to an empty database.
   Useful for testing and initialization."
  []
  (reset! app-state (d/empty-db schema)))

;; ============================================================================
;; Watchers
;; ============================================================================

(defn add-state-watcher
  "Adds a watcher to the app-state atom.
   The watcher function will be called with (key, atom, old-state, new-state)
   whenever the state changes.

   Args:
     key: A unique key for this watcher
     f: Function to call on state changes"
  [key f]
  (add-watch app-state key f))

(defn remove-state-watcher
  "Removes a watcher from the app-state atom.

   Args:
     key: The key of the watcher to remove"
  [key]
  (remove-watch app-state key))

(comment
  ;; Example usage:

  ;; Reset state
  (reset-state!)

  ;; Add a todo
  (apply-tx! [[:db/add -1 :todo/id (random-uuid)]
              [:db/add -1 :todo/text "Build the UI"]
              [:db/add -1 :todo/done? false]
              [:db/add -1 :todo/created-at (System/currentTimeMillis)]])

  ;; Get all todos
  (get-all-entities :todo)

  ;; Add a UI structure
  (apply-tx! [[:db/add -1 :ui/type :root]
              [:db/add -1 :ui/children -2]
              [:db/add -2 :ui/type :column]
              [:db/add -2 :ui/children -3]
              [:db/add -3 :ui/type :label]
              [:db/add -3 :ui/text "Hello, World!"]])

  ;; Get the UI root
  (get-ui-root))
