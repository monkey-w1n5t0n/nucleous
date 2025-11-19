(ns nucleus.cli.capture
  "Quick capture tool for notes and todos"
  (:require [babashka.cli :as cli]
            [clojure.pprint :as pp]
            [nucleus.cli.client :as client]))

(def cli-spec
  {:text {:desc "Text to capture"
          :default nil}
   :dry-run {:desc "Print command without sending"
             :alias :n
             :default false}
   :help {:desc "Show help"
          :alias :h
          :default false}})

(defn print-help []
  (println "nucleus.cli.capture - Quick capture tool for notes and todos")
  (println)
  (println "Usage:")
  (println "  bb capture <text>")
  (println "  bb capture --text <text>")
  (println "  bb capture <text> --dry-run")
  (println)
  (println "Options:")
  (println "  -n, --dry-run  Print the command that would be sent without sending it")
  (println "  -h, --help     Show this help message")
  (println)
  (println "Examples:")
  (println "  bb capture \"Remember to buy milk\"")
  (println "  bb capture \"Fix the bug in auth module\" --dry-run")
  (println)
  (println "Environment:")
  (println "  NUCLEUS_KERNEL_URL  URL of the Nucleus Kernel (default: http://localhost:8080)")
  (println "  ~/.nucleus/token    Authentication token file"))

(defn create-note-command
  "Create a command map for creating a note"
  [text]
  {:type :cmd/create-note
   :payload {:text text
             :created-at (System/currentTimeMillis)}})

(defn run-capture [opts]
  (cond
    (:help opts)
    (print-help)

    (nil? (:text opts))
    (do
      (println "Error: No text provided")
      (println)
      (print-help)
      (System/exit 1))

    :else
    (let [cmd (create-note-command (:text opts))
          dry-run? (:dry-run opts)]
      (if dry-run?
        (do
          (println "DRY RUN - Would send:")
          (pp/pprint cmd)
          (println)
          (println "Request details:")
          (pp/pprint (client/post-command! cmd {:dry-run? true})))
        (do
          (println "Capturing:" (:text opts))
          (try
            (let [result (client/post-command! cmd)]
              (println "Success!")
              (when result
                (pp/pprint result)))
            (catch Exception e
              (println "Error:" (ex-message e))
              (when-let [data (ex-data e)]
                (pp/pprint data))
              (System/exit 1))))))))

;; Main entry point when loaded by bb task
(let [args *command-line-args*
      ;; Parse args - first arg without -- is treated as :text
      opts (if (and (seq args) (not (.startsWith (first args) "-")))
             (assoc (cli/parse-opts (rest args) {:spec cli-spec})
                    :text (first args))
             (cli/parse-opts args {:spec cli-spec}))]
  (run-capture opts))
