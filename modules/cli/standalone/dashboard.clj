#!/usr/bin/env bb

;; Standalone dashboard script that works without external dependencies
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
;; CLI
;; ============================================================================

(defn print-help []
  (println "nucleus.cli.dashboard - View todos (standalone version)")
  (println)
  (println "Usage:")
  (println "  bb standalone/dashboard.clj")
  (println "  bb standalone/dashboard.clj --dry-run")
  (println)
  (println "Options:")
  (println "  --dry-run  Print the request without sending")
  (println "  --help     Show this help"))

(defn parse-args [args]
  {:dry-run? (some #(= "--dry-run" %) args)
   :help? (some #(= "--help" %) args)})

(defn run [opts]
  (cond
    (:help? opts)
    (print-help)

    (:dry-run? opts)
    (do
      (println "DRY RUN - Would send:")
      (println)
      (println "Request would be sent to:")
      (println "  URL: http://localhost:8080/api/todos")
      (println "  Method: GET")
      (println "  Headers:")
      (println "    Authorization: Bearer" (or (read-token) "<no-token>")))

    :else
    (do
      (println "Error: Full HTTP client requires babashka/http-client dependency")
      (println "Please use --dry-run mode or run with: bb dashboard"))))

;; Main
(let [opts (parse-args *command-line-args*)]
  (run opts))
