#!/usr/bin/env bb
;; Verification script for Nucleus Desktop module
;; Checks code structure without requiring external dependencies

(ns verify
  (:require [clojure.java.io :as io]
            [clojure.string :as str]))

(def checks
  {:files
   [{:path "deps.edn"
     :desc "Dependencies file"}
    {:path "src/nucleus/desktop/state.clj"
     :desc "State management"}
    {:path "src/nucleus/desktop/ui.clj"
     :desc "UI rendering engine"}
    {:path "src/nucleus/desktop/main.clj"
     :desc "Application shell"}
    {:path "test/nucleus/desktop/ui_test.clj"
     :desc "UI tests"}]

   :content-checks
   [{:file "deps.edn"
     :contains ["datascript" "humbleui" "transit-clj"]
     :desc "Required dependencies"}
    {:file "src/nucleus/desktop/state.clj"
     :contains ["app-state" "apply-tx!" "d/empty-db" "datascript.core"]
     :desc "State management functions"}
    {:file "src/nucleus/desktop/ui.clj"
     :contains ["render-component" "defmulti" ":ui/type" "humbleui"]
     :desc "UI rendering multimethod"}
    {:file "src/nucleus/desktop/main.clj"
     :contains ["init!" "shutdown!" "make-ui" "decode-transit"]
     :desc "Application lifecycle"}
    {:file "test/nucleus/desktop/ui_test.clj"
     :contains ["deftest" "test-render-label" "test-state-integration"]
     :desc "Test cases"}]})

(defn file-exists? [path]
  (.exists (io/file path)))

(defn file-contains? [path terms]
  (let [content (slurp path)]
    (every? #(str/includes? content %) terms)))

(defn check-files []
  (println "\n=== File Structure Check ===")
  (let [results
        (for [{:keys [path desc]} (:files checks)]
          (let [full-path (str "modules/desktop/" path)
                exists? (file-exists? full-path)]
            (printf "  [%s] %s (%s)\n"
                    (if exists? "✓" "✗")
                    desc
                    path)
            exists?))]
    (flush)
    (every? true? results)))

(defn check-content []
  (println "\n=== Content Check ===")
  (let [results
        (for [{:keys [file contains desc]} (:content-checks checks)]
          (let [full-path (str "modules/desktop/" file)
                valid? (and (file-exists? full-path)
                           (file-contains? full-path contains))]
            (printf "  [%s] %s\n"
                    (if valid? "✓" "✗")
                    desc)
            valid?))]
    (flush)
    (every? true? results)))

(defn count-lines [path]
  (if (file-exists? path)
    (count (str/split-lines (slurp path)))
    0))

(defn show-stats []
  (println "\n=== Code Statistics ===")
  (let [files ["src/nucleus/desktop/state.clj"
               "src/nucleus/desktop/ui.clj"
               "src/nucleus/desktop/main.clj"
               "test/nucleus/desktop/ui_test.clj"]
        stats (for [f files]
                (let [full-path (str "modules/desktop/" f)
                      lines (count-lines full-path)]
                  [f lines]))
        total (reduce + (map second stats))]
    (doseq [[f lines] stats]
      (printf "  %s: %d lines\n" f lines))
    (printf "  Total: %d lines\n" total)
    (flush)))

(defn verify-namespace-structure []
  (println "\n=== Namespace Structure ===")
  (let [namespaces
        [["state.clj" "nucleus.desktop.state"]
         ["ui.clj" "nucleus.desktop.ui"]
         ["main.clj" "nucleus.desktop.main"]
         ["ui_test.clj" "nucleus.desktop.ui-test"]]
        results
        (for [[file expected-ns] namespaces]
          (let [full-path (str "modules/desktop/src/nucleus/desktop/" file)
                test-path (str "modules/desktop/test/nucleus/desktop/" file)
                path (if (file-exists? full-path) full-path test-path)]
            (if (file-exists? path)
              (let [content (slurp path)
                    has-ns? (str/includes? content expected-ns)]
                (printf "  [%s] %s → %s\n"
                        (if has-ns? "✓" "✗")
                        file
                        expected-ns)
                has-ns?)
              (do
                (printf "  [✗] %s (not found)\n" file)
                false))))]
    (flush)
    (every? true? results)))

(defn -main []
  (println "\n╔════════════════════════════════════════════╗")
  (println "║  Nucleus Desktop Verification              ║")
  (println "╚════════════════════════════════════════════╝")

  (let [files-ok? (check-files)
        content-ok? (check-content)
        ns-ok? (verify-namespace-structure)
        _ (show-stats)
        all-ok? (and files-ok? content-ok? ns-ok?)]

    (println "\n=== Summary ===")
    (printf "  File Structure: %s\n" (if files-ok? "PASS" "FAIL"))
    (printf "  Content Check: %s\n" (if content-ok? "PASS" "FAIL"))
    (printf "  Namespace Structure: %s\n" (if ns-ok? "PASS" "FAIL"))
    (println)

    (if all-ok?
      (do
        (println "✅ All checks passed!")
        (println "\nThe Nucleus Desktop module is ready!")
        (println "\nNext steps:")
        (println "  1. Install dependencies: clojure -P")
        (println "  2. Run tests: clojure -M:test -m clojure.test nucleus.desktop.ui-test")
        (println "  3. Start application: clojure -M -m nucleus.desktop.main")
        (System/exit 0))
      (do
        (println "❌ Some checks failed!")
        (System/exit 1)))))

(-main)
