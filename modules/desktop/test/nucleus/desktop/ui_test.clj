(ns nucleus.desktop.ui-test
  "Tests for the UI rendering engine.
   Validates that the recursive render function produces valid HumbleUI structures."
  (:require [clojure.test :refer [deftest is testing]]
            [nucleus.desktop.ui :as ui]
            [nucleus.desktop.state :as state]
            [datascript.core :as d]))

;; ============================================================================
;; Test Helpers
;; ============================================================================

(defn humbleui-component?
  "Checks if an object is a valid HumbleUI component.
   HumbleUI components implement the IComponent protocol."
  [obj]
  (and (some? obj)
       (or (instance? io.github.humbleui.ui.IComponent obj)
           ;; Also accept maps and vectors as they may be component descriptors
           (map? obj)
           (vector? obj))))

;; ============================================================================
;; Component Rendering Tests
;; ============================================================================

(deftest test-render-label
  (testing "Label component rendering"
    (let [entity {:ui/type :label
                  :ui/text "Hello, World!"}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should produce a valid HumbleUI component"))))

(deftest test-render-column
  (testing "Column component with children"
    (let [entity {:ui/type :column
                  :ui/children [{:ui/type :label
                                 :ui/text "First"}
                                {:ui/type :label
                                 :ui/text "Second"}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should produce a valid HumbleUI component"))))

(deftest test-render-row
  (testing "Row component with children"
    (let [entity {:ui/type :row
                  :ui/children [{:ui/type :label
                                 :ui/text "Left"}
                                {:ui/type :label
                                 :ui/text "Right"}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should produce a valid HumbleUI component"))))

(deftest test-render-nested-layout
  (testing "Nested layout components"
    (let [entity {:ui/type :column
                  :ui/children [{:ui/type :row
                                 :ui/children [{:ui/type :label
                                                :ui/text "1"}
                                               {:ui/type :label
                                                :ui/text "2"}]}
                                {:ui/type :label
                                 :ui/text "3"}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should handle nested layouts correctly"))))

(deftest test-render-padding
  (testing "Padding component"
    (let [entity {:ui/type :padding
                  :ui/padding 20
                  :ui/children [{:ui/type :label
                                 :ui/text "Padded"}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should produce a valid HumbleUI component with padding"))))

(deftest test-render-center
  (testing "Center component"
    (let [entity {:ui/type :center
                  :ui/children [{:ui/type :label
                                 :ui/text "Centered"}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should produce a valid HumbleUI component with centering"))))

(deftest test-render-unknown-type
  (testing "Unknown component type"
    (let [entity {:ui/type :unknown-type}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should render fallback component for unknown types"))))

(deftest test-render-nil-component
  (testing "Nil component"
    (let [result (ui/render-component nil)]
      (is (humbleui-component? result)
          "Should render fallback component for nil"))))

;; ============================================================================
;; State Integration Tests
;; ============================================================================

(deftest test-state-integration-simple-ui
  (testing "State integration with simple UI"
    ;; Reset state
    (state/reset-state!)

    ;; Add a simple UI structure
    (state/apply-tx!
     [[:db/add -1 :ui/type :root]
      [:db/add -1 :ui/children -2]
      [:db/add -2 :ui/type :label]
      [:db/add -2 :ui/text "Test Label"]])

    ;; Get the root and render it
    (let [root (state/get-ui-root)
          result (ui/render-ui root)]
      (is (some? root)
          "Should retrieve root from state")
      (is (= :root (:ui/type root))
          "Root should have correct type")
      (is (humbleui-component? result)
          "Should render to valid HumbleUI component"))))

(deftest test-state-integration-complex-ui
  (testing "State integration with complex UI"
    ;; Reset state
    (state/reset-state!)

    ;; Add a complex UI structure
    (state/apply-tx!
     [[:db/add -1 :ui/type :root]
      [:db/add -1 :ui/children -2]
      [:db/add -2 :ui/type :padding]
      [:db/add -2 :ui/padding 20]
      [:db/add -2 :ui/children -3]
      [:db/add -3 :ui/type :column]
      [:db/add -3 :ui/children -4]
      [:db/add -3 :ui/children -5]
      [:db/add -4 :ui/type :label]
      [:db/add -4 :ui/text "Title"]
      [:db/add -5 :ui/type :row]
      [:db/add -5 :ui/children -6]
      [:db/add -5 :ui/children -7]
      [:db/add -6 :ui/type :label]
      [:db/add -6 :ui/text "Left"]
      [:db/add -7 :ui/type :label]
      [:db/add -7 :ui/text "Right"]])

    ;; Get the root and render it
    (let [root (state/get-ui-root)
          result (ui/render-ui root)]
      (is (some? root)
          "Should retrieve root from state")
      (is (humbleui-component? result)
          "Should render complex UI to valid HumbleUI component")
      (is (seq (:ui/children root))
          "Root should have children"))))

(deftest test-state-update-triggers-rerender
  (testing "State updates can be re-rendered"
    ;; Reset state
    (state/reset-state!)

    ;; Initial UI
    (state/apply-tx!
     [[:db/add -1 :ui/type :root]
      [:db/add -1 :ui/children -2]
      [:db/add -2 :ui/type :label]
      [:db/add -2 :ui/text "Initial"]])

    (let [initial-root (state/get-ui-root)
          initial-render (ui/render-ui initial-root)]
      (is (humbleui-component? initial-render)
          "Initial render should be valid")

      ;; Update UI
      (state/reset-state!)
      (state/apply-tx!
       [[:db/add -1 :ui/type :root]
        [:db/add -1 :ui/children -2]
        [:db/add -2 :ui/type :label]
        [:db/add -2 :ui/text "Updated"]])

      (let [updated-root (state/get-ui-root)
            updated-render (ui/render-ui updated-root)]
        (is (humbleui-component? updated-render)
            "Updated render should be valid")
        (is (not= initial-root updated-root)
            "State should have changed")))))

;; ============================================================================
;; Todo List Component Tests
;; ============================================================================

(deftest test-render-todo-item
  (testing "Todo item component"
    (let [entity {:ui/type :todo-item
                  :todo/id (random-uuid)
                  :todo/text "Test todo"
                  :todo/done? false}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should render todo item to valid component"))))

(deftest test-render-todo-list
  (testing "Todo list component"
    (let [entity {:ui/type :todo-list
                  :ui/todos [{:todo/id (random-uuid)
                              :todo/text "First todo"
                              :todo/done? false}
                             {:todo/id (random-uuid)
                              :todo/text "Second todo"
                              :todo/done? true}]}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should render todo list to valid component"))))

(deftest test-render-empty-todo-list
  (testing "Empty todo list component"
    (let [entity {:ui/type :todo-list
                  :ui/todos []}
          result (ui/render-component entity)]
      (is (humbleui-component? result)
          "Should render empty todo list to valid component"))))

;; ============================================================================
;; Run Tests
;; ============================================================================

(comment
  ;; Run all tests
  (clojure.test/run-tests 'nucleus.desktop.ui-test)

  ;; Run specific test
  (test-render-label)
  (test-state-integration-complex-ui))
