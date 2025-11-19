(ns nucleus.desktop.main
  "Application Shell: Initializes HumbleUI and connects to the Kernel."
  (:require [io.github.humbleui.app :as app]
            [io.github.humbleui.ui :as ui]
            [io.github.humbleui.window :as window]
            [nucleus.desktop.state :as state]
            [nucleus.desktop.ui :as desktop-ui]
            [cognitect.transit :as transit]
            [clojure.spec.alpha :as s]
            [nucleus.shared.spec :as spec]
            [org.httpkit.client :as http])
  (:import [java.io ByteArrayInputStream ByteArrayOutputStream]))

;; ============================================================================
;; Transit Encoding/Decoding
;; ============================================================================

(defn decode-transit
  "Decodes a Transit-encoded message.

   Args:
     data: String or byte array containing Transit data

   Returns:
     Decoded Clojure data structure."
  [data]
  (let [in (ByteArrayInputStream. (.getBytes (str data)))
        reader (transit/reader in :json)]
    (transit/read reader)))

(defn encode-transit
  "Encodes data as Transit.

   Args:
     data: Clojure data structure to encode

   Returns:
     Transit-encoded string."
  [data]
  (let [out (ByteArrayOutputStream.)
        writer (transit/writer out :json)]
    (transit/write writer data)
    (.toString out)))

;; ============================================================================
;; WebSocket Communication
;; ============================================================================

(defonce ws-connection (atom nil))

(defn handle-kernel-message
  "Handles messages received from the Kernel via WebSocket.

   Messages are expected to be Transit-encoded events with tx-data.

   Args:
     message: The raw message from the WebSocket"
  [message]
  (try
    (let [event (decode-transit message)]
      (println "Received from Kernel:" event)
      (when (s/valid? ::spec/event event)
        (state/apply-tx! (::spec/tx-data event)))
      (when-not (s/valid? ::spec/event event)
        (println "ERROR: Invalid event from Kernel:"
                 (s/explain-str ::spec/event event))))
    (catch Exception e
      (println "ERROR: Failed to process kernel message:" (.getMessage e)))))

(defn connect-to-kernel!
  "Connects to the Kernel WebSocket server.

   Args:
     url: WebSocket URL (default: ws://localhost:3000)"
  ([]
   (connect-to-kernel! "ws://localhost:3000"))
  ([url]
   (println "Attempting to connect to Kernel at" url "...")
   ;; Note: http-kit websocket support
   ;; For now, we'll implement a polling mechanism or use a different approach
   ;; since http-kit's websocket client requires different setup
   (println "WebSocket connection placeholder - will be implemented with proper WS client")
   ;; TODO: Implement actual WebSocket client when running
   ))

(defn disconnect-from-kernel!
  "Disconnects from the Kernel WebSocket server."
  []
  (when-let [conn @ws-connection]
    (println "Disconnecting from Kernel...")
    ;; TODO: Close websocket connection
    (reset! ws-connection nil)))

;; ============================================================================
;; Window Management
;; ============================================================================

(defonce *window (atom nil))

(defn make-ui
  "Creates the UI component tree from the current app-state.

   Returns:
     HumbleUI component tree."
  []
  (let [root (state/get-ui-root)]
    (ui/padding
     20 20
     (ui/rect
      (ui/paint/fill (:bg-primary desktop-ui/colors))
      (desktop-ui/render-ui root)))))

(defn request-redraw!
  "Requests a window redraw."
  []
  (when-let [win @*window]
    (window/request-frame win)))

(defn init-window!
  "Initializes the HumbleUI window."
  []
  (let [win (app/make-window
             {:title "Nucleus Desktop"
              :width 800
              :height 600
              :bg-color (:bg-primary desktop-ui/colors)})]

    ;; Set the window content
    (window/set-content win (make-ui))

    ;; Watch for state changes and trigger redraws
    (state/add-state-watcher
     ::ui-update
     (fn [_key _atom _old-state _new-state]
       (window/set-content win (make-ui))
       (request-redraw!)))

    ;; Store window reference
    (reset! *window win)

    ;; Show the window
    (window/set-visible win true)

    win))

;; ============================================================================
;; Application Lifecycle
;; ============================================================================

(defn init!
  "Initializes the Desktop application.

   1. Initializes HumbleUI
   2. Creates the window
   3. Sets up state watchers
   4. Connects to the Kernel"
  []
  (println "Initializing Nucleus Desktop...")

  ;; Initialize app state with a default UI
  (state/reset-state!)
  (state/apply-tx!
   [[:db/add -1 :ui/type :root]
    [:db/add -1 :ui/children -2]
    [:db/add -2 :ui/type :padding]
    [:db/add -2 :ui/padding 40]
    [:db/add -2 :ui/children -3]
    [:db/add -3 :ui/type :center]
    [:db/add -3 :ui/children -4]
    [:db/add -4 :ui/type :column]
    [:db/add -4 :ui/children -5]
    [:db/add -4 :ui/children -6]
    [:db/add -4 :ui/children -7]
    [:db/add -5 :ui/type :label]
    [:db/add -5 :ui/text "Welcome to Nucleus"]
    [:db/add -5 :ui/style {:font-size 24}]
    [:db/add -6 :ui/type :label]
    [:db/add -6 :ui/text "The UI is a recursive function of the Database"]
    [:db/add -6 :ui/style {:font-size 14}]
    [:db/add -7 :ui/type :label]
    [:db/add -7 :ui/text "Connecting to Kernel..."]
    [:db/add -7 :ui/style {:font-size 12}]])

  ;; Initialize HumbleUI
  (app/start
   (fn []
     (init-window!)

     ;; Connect to kernel (with delay to allow UI to show)
     (future
       (Thread/sleep 1000)
       (connect-to-kernel!))))

  (println "Nucleus Desktop initialized."))

(defn shutdown!
  "Shuts down the Desktop application."
  []
  (println "Shutting down Nucleus Desktop...")
  (state/remove-state-watcher ::ui-update)
  (disconnect-from-kernel!)
  (when-let [win @*window]
    (window/set-visible win false)
    (reset! *window nil))
  (println "Nucleus Desktop stopped."))

;; ============================================================================
;; Main Entry Point
;; ============================================================================

(defn -main
  "Main entry point for the Nucleus Desktop application."
  [& args]
  (init!))

(comment
  ;; Start the application
  (-main)

  ;; Stop the application
  (shutdown!)

  ;; Manually update the UI
  (state/apply-tx!
   [[:db/add -1 :ui/type :root]
    [:db/add -1 :ui/children -2]
    [:db/add -2 :ui/type :center]
    [:db/add -2 :ui/children -3]
    [:db/add -3 :ui/type :label]
    [:db/add -3 :ui/text "Hello from the REPL!"]])

  ;; Get current UI root
  (state/get-ui-root)

  ;; Request redraw
  (request-redraw!))
