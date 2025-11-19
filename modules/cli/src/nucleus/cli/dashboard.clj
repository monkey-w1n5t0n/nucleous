(ns nucleus.cli.dashboard
  "Dashboard tool to view active todos from the Kernel"
  (:require [babashka.cli :as cli]
            [clojure.string :as str]
            [nucleus.cli.client :as client]))

(def cli-spec
  {:dry-run {:desc "Print request without sending"
             :alias :n
             :default false}
   :help {:desc "Show help"
          :alias :h
          :default false}})

(defn print-help []
  (println "nucleus.cli.dashboard - View active todos from the Nucleus Kernel")
  (println)
  (println "Usage:")
  (println "  bb dashboard")
  (println "  bb dashboard --dry-run")
  (println)
  (println "Options:")
  (println "  -n, --dry-run  Print the request that would be sent without sending it")
  (println "  -h, --help     Show this help message")
  (println)
  (println "Environment:")
  (println "  NUCLEUS_KERNEL_URL  URL of the Nucleus Kernel (default: http://localhost:8080)")
  (println "  ~/.nucleus/token    Authentication token file"))

(defn format-timestamp
  "Format a timestamp to a readable date string"
  [ts]
  (if ts
    (-> (java.time.Instant/ofEpochMilli ts)
        (.atZone (java.time.ZoneId/systemDefault))
        (.format (java.time.format.DateTimeFormatter/ofPattern "yyyy-MM-dd HH:mm")))
    "N/A"))

(defn print-todo [idx todo]
  (let [done? (:todo/done? todo false)
        text (:todo/text todo "")
        created (:todo/created-at todo)
        checkbox (if done? "[✓]" "[ ]")]
    (println (str idx ". " checkbox " " text))
    (when created
      (println (str "   Created: " (format-timestamp created))))
    (println)))

(defn print-todos [todos]
  (println)
  (println "=== Active Todos ===")
  (println)

  (if (empty? todos)
    (println "No active todos found.")
    (let [active-todos (remove :todo/done? todos)]
      (if (empty? active-todos)
        (do
          (println "No active todos! All done!")
          (println)
          (println (str "(" (count todos) " completed todos)")))
        (do
          (doall (map-indexed (fn [idx todo]
                                (print-todo (inc idx) todo))
                              active-todos))
          (let [done-count (- (count todos) (count active-todos))]
            (when (pos? done-count)
              (println)
              (println (str "(" done-count " completed todos)"))))))))
  (println))

(defn run-dashboard [opts]
  (cond
    (:help opts)
    (print-help)

    (:dry-run opts)
    (do
      (println "DRY RUN - Would send:")
      (clojure.pprint/pprint (client/get-todos! {:dry-run? true})))

    :else
    (try
      (let [todos (client/get-todos!)]
        (print-todos todos))
      (catch Exception e
        (println "Error:" (ex-message e))
        (when-let [data (ex-data e)]
          (clojure.pprint/pprint data))
        (System/exit 1)))))

;; Main entry point when loaded by bb task
(let [args *command-line-args*
      opts (cli/parse-opts args {:spec cli-spec})]
  (run-dashboard opts))
