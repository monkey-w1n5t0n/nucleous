(ns nucleus.shared.api
  "Command factory functions for creating properly formatted commands.
   Used by Desktop (Agent B) and CLI (Agent D) modules."
  (:require [nucleus.shared.spec :as spec]
            [clojure.spec.alpha :as s]))

;; ============================================================================
;; Command Factories
;; ============================================================================

(defn make-create-todo-cmd
  "Creates a command to create a new todo item.

   Args:
   - text: The todo text (non-empty string)

   Returns:
   A map matching ::spec/command with:
   - ::spec/type :create-todo
   - ::spec/payload {:text text}"
  [text]
  {:pre [(s/valid? ::spec/non-empty-string text)]}
  {::spec/type :create-todo
   ::spec/payload {:text text}})

(defn make-search-cmd
  "Creates a command to search for items.

   Args:
   - query: The search query (non-empty string)

   Returns:
   A map matching ::spec/command with:
   - ::spec/type :search
   - ::spec/payload {:query query}"
  [query]
  {:pre [(s/valid? ::spec/non-empty-string query)]}
  {::spec/type :search
   ::spec/payload {:query query}})

(defn make-list-todos-cmd
  "Creates a command to list all todos.

   Returns:
   A map matching ::spec/command with:
   - ::spec/type :list-todos
   - ::spec/payload {}"
  []
  {::spec/type :list-todos
   ::spec/payload {}})

(defn make-toggle-todo-cmd
  "Creates a command to toggle a todo's done status.

   Args:
   - todo-id: The UUID of the todo to toggle

   Returns:
   A map matching ::spec/command with:
   - ::spec/type :toggle-todo
   - ::spec/payload {:id todo-id}"
  [todo-id]
  {:pre [(s/valid? ::spec/id todo-id)]}
  {::spec/type :toggle-todo
   ::spec/payload {:id todo-id}})

(defn make-delete-todo-cmd
  "Creates a command to delete a todo.

   Args:
   - todo-id: The UUID of the todo to delete

   Returns:
   A map matching ::spec/command with:
   - ::spec/type :delete-todo
   - ::spec/payload {:id todo-id}"
  [todo-id]
  {:pre [(s/valid? ::spec/id todo-id)]}
  {::spec/type :delete-todo
   ::spec/payload {:id todo-id}})
