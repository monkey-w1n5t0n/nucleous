(ns nucleus.cli.auth
  "Authentication token management for CLI"
  (:require [babashka.fs :as fs]
            [clojure.string :as str]))

(def token-path
  "Path to the authentication token file"
  (str (fs/expand-home "~/.nucleus/token")))

(defn read-token
  "Read the authentication token from ~/.nucleus/token
   Returns nil if the file doesn't exist or is empty."
  []
  (when (fs/exists? token-path)
    (let [token (-> (slurp token-path)
                    str/trim)]
      (when-not (str/blank? token)
        token))))

(defn write-token!
  "Write an authentication token to ~/.nucleus/token"
  [token]
  (fs/create-dirs (fs/parent token-path))
  (spit token-path token)
  (fs/set-posix-file-permissions token-path "rw-------"))

(defn ensure-token!
  "Ensure a valid token exists, or throw an error with instructions"
  []
  (or (read-token)
      (throw (ex-info
              (str "No authentication token found.\n"
                   "Please create a token file at: " token-path "\n"
                   "Or use: echo 'your-token-here' > " token-path)
              {:type ::no-token}))))
