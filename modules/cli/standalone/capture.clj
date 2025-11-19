#!/usr/bin/env bb

;; Standalone capture script that works without external dependencies
;; Uses built-in babashka libraries only

(require '[clojure.pprint :as pp]
         '[clojure.string :as str]
         '[babashka.fs :as fs])

;; ============================================================================
;; Auth
;; ============================================================================

(def token-path (str (fs/expand-home "~/.nucleus/token")))

(defn read-token []
  (when (fs/exists? token-path)
    (let [token (-> (slurp token-path) str/trim)]
      (when-not (str/blank? token) token))))

;; ============================================================================
;; Command Creation
;; ============================================================================

(defn create-note-command [text]
  {:type :cmd/create-note
   :payload {:text text
             :created-at (System/currentTimeMillis)}})

;; ============================================================================
;; CLI
;; ============================================================================

(defn print-help []
  (println "nucleus.cli.capture - Quick capture tool (standalone version)")
  (println)
  (println "Usage:")
  (println "  bb standalone/capture.clj <text>")
  (println "  bb standalone/capture.clj <text> --dry-run")
  (println)
  (println "Options:")
  (println "  --dry-run  Print the command without sending")
  (println "  --help     Show this help")
  (println)
  (println "Examples:")
  (println "  bb standalone/capture.clj \"Remember to buy milk\"")
  (println "  bb standalone/capture.clj \"Test\" --dry-run"))

(defn parse-args [args]
  (let [dry-run? (some #(= "--dry-run" %) args)
        help? (some #(= "--help" %) args)
        text-args (remove #(str/starts-with? % "--") args)
        text (str/join " " text-args)]
    {:text (when-not (str/blank? text) text)
     :dry-run? dry-run?
     :help? help?}))

(defn run [opts]
  (cond
    (:help? opts)
    (print-help)

    (nil? (:text opts))
    (do
      (println "Error: No text provided")
      (println)
      (print-help)
      (System/exit 1))

    :else
    (let [cmd (create-note-command (:text opts))]
      (if (:dry-run? opts)
        (do
          (println "DRY RUN - Would send:")
          (pp/pprint cmd)
          (println)
          (println "Request would be sent to:")
          (println "  URL: http://localhost:8080/api/command")
          (println "  Method: POST")
          (println "  Headers:")
          (println "    Authorization: Bearer" (or (read-token) "<no-token>"))
          (println "    Content-Type: application/json"))
        (do
          (println "Error: Full HTTP client requires cheshire dependency")
          (println "Please use --dry-run mode or run with: bb capture \"text\"")
          (println)
          (println "Command that would be sent:")
          (pp/pprint cmd))))))

;; Main
(let [opts (parse-args *command-line-args*)]
  (run opts))
