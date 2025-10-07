(ns app.ajax
  (:require [ajax.core :as ajax :refer [GET POST ajax-request]]
            [ajax.edn :as edn]
            [app.state :refer [db-problems]]
            [cljs.pprint]
            [clojure.set]))

(defn printing-handler [response]
  (.log js/console (str response)))

(defn error-handler [{:keys [status status-text]}]
  (.log js/console (str "something bad happened: " status " " status-text)))

(defn ajax-edn
  [method]
  {:format          (edn/edn-request-format)
   :response-format (edn/edn-response-format)
   :method          method})

(defn ipsum
  ""
  []
  (->> {:uri           "http://localhost:7999/api/ipsum"
        :handler       (fn [[_ data]] (println "this is data " data))
        :error-handler (fn [[_ msg]] (set! (.-location js/window) "/"))
        ;; :body          (doto (js/FormData.) (.append "ipsum" "dolor"))
        :params        {:message "Hello World"
                        :user    "Bob"}}
       (merge (ajax-edn :post))
       ajax-request))

(defn rename-problems-key [data]
  (mapv #(clojure.set/rename-keys % {:_id :id}) data))

(defn get-problems
  ""
  []
  (->> {:uri           "http://localhost:7999/api/problems"
        :handler       (fn [[_ data]] (let [problem-data (rename-problems-key data)
                                            p            (cljs.pprint/pprint (type problem-data))]
                                        (reset! db-problems problem-data)))
        :error-handler (fn [[_ msg]] (set! (.-location js/window) "/"))}
       (merge (ajax-edn :get))
       ajax-request))

(comment
  (get-problems)
  
  (take 1 @db-problems)
  (take 1 app.data/problems)

  @db-problems

  (reset! db-problems [])
  
  )
