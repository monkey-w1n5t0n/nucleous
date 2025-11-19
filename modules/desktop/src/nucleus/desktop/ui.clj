(ns nucleus.desktop.ui
  "The Lisp-to-Pixel Engine: Recursive UI rendering from database entities.
   DO NOT write hardcoded layouts - the Kernel dictates UI structure via DB."
  (:require [io.github.humbleui.ui :as ui]
            [io.github.humbleui.core :as core]
            [io.github.humbleui.paint :as paint]))

;; ============================================================================
;; Color Palette
;; ============================================================================

(def colors
  {:bg-primary   0xFF1E1E1E
   :bg-secondary 0xFF2D2D2D
   :text-primary 0xFFCCCCCC
   :text-secondary 0xFF808080
   :accent       0xFF007ACC
   :success      0xFF4EC9B0
   :error        0xFFF48771})

;; ============================================================================
;; Styles
;; ============================================================================

(defn make-padding
  "Creates padding configuration."
  ([all] {:horizontal all :vertical all})
  ([h v] {:horizontal h :vertical v}))

(def default-padding (make-padding 10))

;; ============================================================================
;; Component Rendering Multimethod
;; ============================================================================

(defmulti render-component
  "Renders a UI component based on its :ui/type.
   This is the core of the Lisp-to-Pixel engine.

   The Kernel sends DB transactions that define the UI structure.
   This function recursively transforms DB entities into HumbleUI components.

   Args:
     entity: A map containing at least :ui/type

   Returns:
     A HumbleUI component."
  (fn [entity]
    (or (:ui/type entity) :unknown)))

;; ============================================================================
;; Primitive Components
;; ============================================================================

(defmethod render-component :label
  [{:keys [ui/text ui/style] :or {style {}}}]
  (ui/label
   (merge {:font-size 14
           :color (:text-primary colors)}
          style)
   (str text)))

(defmethod render-component :button
  [{:keys [ui/text ui/on-click ui/style] :or {style {}}}]
  (ui/button
   (fn []
     (when on-click
       (on-click)))
   (ui/label
    (merge {:font-size 14
            :color (:text-primary colors)}
           style)
    (str text))))

(defmethod render-component :text-input
  [{:keys [ui/text ui/placeholder ui/on-change ui/style] :or {style {}}}]
  (ui/text-field
   {:text (atom (or text ""))
    :placeholder (or placeholder "")
    :on-change (or on-change identity)}))

;; ============================================================================
;; Layout Components
;; ============================================================================

(defmethod render-component :column
  [{:keys [ui/children ui/style] :or {style {}}}]
  (let [child-components (mapv render-component (or children []))]
    (ui/column
     (into [] child-components))))

(defmethod render-component :row
  [{:keys [ui/children ui/style] :or {style {}}}]
  (let [child-components (mapv render-component (or children []))]
    (ui/row
     (into [] child-components))))

(defmethod render-component :padding
  [{:keys [ui/children ui/padding] :or {padding default-padding}}]
  (let [child (first children)
        p (if (map? padding)
            padding
            (make-padding padding))]
    (ui/padding
     (:horizontal p) (:vertical p)
     (render-component child))))

(defmethod render-component :center
  [{:keys [ui/children]}]
  (let [child (first children)]
    (ui/center
     (render-component child))))

(defmethod render-component :rect
  [{:keys [ui/children ui/color] :or {color (:bg-secondary colors)}}]
  (let [child (first children)]
    (ui/rect
     (paint/fill color)
     (render-component child))))

;; ============================================================================
;; Container Components
;; ============================================================================

(defmethod render-component :root
  [{:keys [ui/children]}]
  (let [child-components (mapv render-component (or children []))]
    (if (= 1 (count child-components))
      (first child-components)
      (ui/column
       (into [] child-components)))))

;; ============================================================================
;; Domain-Specific Components
;; ============================================================================

(defmethod render-component :todo-item
  [{:keys [todo/id todo/text todo/done? ui/on-toggle]}]
  (ui/row
   [(ui/checkbox
     {:checked (atom (boolean done?))
      :on-change (fn [checked]
                   (when on-toggle
                     (on-toggle id checked)))})
    (ui/gap 10 0)
    (ui/label
     {:font-size 14
      :color (if done?
               (:text-secondary colors)
               (:text-primary colors))}
     (str text))]))

(defmethod render-component :todo-list
  [{:keys [ui/todos]}]
  (let [todo-components (mapv #(render-component (assoc % :ui/type :todo-item))
                              (or todos []))]
    (ui/column
     (into [] todo-components))))

;; ============================================================================
;; Fallback
;; ============================================================================

(defmethod render-component :unknown
  [entity]
  (ui/label
   {:font-size 12
    :color (:error colors)}
   (str "Unknown component type: " (pr-str entity))))

(defmethod render-component nil
  [_]
  (ui/label
   {:font-size 12
    :color (:error colors)}
   "Nil component"))

;; ============================================================================
;; Root Rendering Function
;; ============================================================================

(defn render-ui
  "Renders the entire UI tree from a root entity.

   Args:
     root-entity: The root entity from the database

   Returns:
     A HumbleUI component tree."
  [root-entity]
  (if root-entity
    (render-component root-entity)
    (ui/center
     (ui/label
      {:font-size 16
       :color (:text-secondary colors)}
      "No UI defined in database"))))

;; ============================================================================
;; Example UI Structures
;; ============================================================================

(comment
  ;; Simple label example
  (render-component {:ui/type :label
                     :ui/text "Hello, Nucleus!"})

  ;; Column with children
  (render-component {:ui/type :column
                     :ui/children [{:ui/type :label
                                    :ui/text "First"}
                                   {:ui/type :label
                                    :ui/text "Second"}]})

  ;; Root with padding and centering
  (render-component {:ui/type :root
                     :ui/children [{:ui/type :padding
                                    :ui/padding 20
                                    :ui/children [{:ui/type :center
                                                   :ui/children [{:ui/type :label
                                                                  :ui/text "Centered!"}]}]}]})

  ;; Todo list example
  (render-component {:ui/type :todo-list
                     :ui/todos [{:todo/id (random-uuid)
                                 :todo/text "Build the UI"
                                 :todo/done? false}
                                {:todo/id (random-uuid)
                                 :todo/text "Connect to Kernel"
                                 :todo/done? false}]}))
