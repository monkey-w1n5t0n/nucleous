(ns nucleus.cli.client
  "HTTP client for communicating with the Nucleus Kernel"
  (:require [babashka.http-client :as http]
            [cheshire.core :as json]
            [nucleus.cli.auth :as auth]))

(def default-kernel-url
  "Default URL for the Nucleus Kernel"
  "http://localhost:8080")

(defn get-kernel-url
  "Get the kernel URL from environment or use default"
  []
  (or (System/getenv "NUCLEUS_KERNEL_URL")
      default-kernel-url))

(defn ->transit
  "Convert Clojure data to Transit JSON string
   For now, we'll use regular JSON with keyword conversion
   since Babashka's Transit support may be limited."
  [data]
  (json/generate-string data {:key-fn name}))

(defn <-transit
  "Parse Transit JSON string to Clojure data
   For now, we'll use regular JSON parsing."
  [s]
  (json/parse-string s true))

(defn post-command!
  "Send a command to the Nucleus Kernel

   cmd-map should be a map with:
   - :type - keyword command type (e.g., :cmd/create-note)
   - :payload - map of command data

   Options:
   - :dry-run? - if true, return the command that would be sent without sending it
   - :token - authentication token (defaults to reading from ~/.nucleus/token)"
  ([cmd-map] (post-command! cmd-map {}))
  ([cmd-map opts]
   (let [token (or (:token opts) (auth/ensure-token!))
         kernel-url (get-kernel-url)
         command-url (str kernel-url "/api/command")
         payload (->transit cmd-map)]

     (if (:dry-run? opts)
       {:dry-run true
        :url command-url
        :method :post
        :headers {"Authorization" (str "Bearer " token)
                  "Content-Type" "application/json"}
        :body cmd-map}

       (let [response (http/post command-url
                                 {:headers {"Authorization" (str "Bearer " token)
                                            "Content-Type" "application/json"}
                                  :body payload
                                  :throw false})]
         (if (< (:status response) 400)
           (if-let [body (:body response)]
             (<-transit body)
             {:status :success})
           (throw (ex-info
                   (str "Command failed with status " (:status response))
                   {:status (:status response)
                    :body (:body response)}))))))))

(defn get-todos!
  "Fetch active todos from the Kernel

   Options:
   - :dry-run? - if true, return the request that would be sent without sending it
   - :token - authentication token (defaults to reading from ~/.nucleus/token)"
  ([] (get-todos! {}))
  ([opts]
   (let [token (or (:token opts) (auth/ensure-token!))
         kernel-url (get-kernel-url)
         todos-url (str kernel-url "/api/todos")]

     (if (:dry-run? opts)
       {:dry-run true
        :url todos-url
        :method :get
        :headers {"Authorization" (str "Bearer " token)}}

       (let [response (http/get todos-url
                                {:headers {"Authorization" (str "Bearer " token)}
                                 :throw false})]
         (if (< (:status response) 400)
           (<-transit (:body response))
           (throw (ex-info
                   (str "Failed to fetch todos with status " (:status response))
                   {:status (:status response)
                    :body (:body response)}))))))))
