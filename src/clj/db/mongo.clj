(ns db.mongo
  (:require [mount.core :as mount]
            [monger.core :as mg]
            [monger.credentials :as mcr]
            [monger.collection :as mc]
            [monger.util :as mu]
            [monger.result :refer [acknowledged?]]
            [wrench.core :as cfg]
            [mount.core :as mount]
            [clojure.set])
  (:import [org.bson.types ObjectId]
           [com.mongodb MongoOptions ServerAddress]))

(cfg/def admin-db
  {:name    :mongo/admin-db
   :spec    string?
   :default nil
   :require true})

(cfg/def user
  {:name    :mongo/user
   :spec    string?
   :default nil
   :require true})

(cfg/def pwd
  {:name    :mongo/pwd
   :spec    string?
   :default nil
   :require true
   :secret  true})

(cfg/def host
  {:name    :mongo/host
   :spec    string?
   :default nil
   :require true})

(cfg/def db-name
  {:name    :mongo/db-name
   :spec    string?
   :default nil
   :require true})

(defn get-conn []
  (let [adb      admin-db
        usr      user
        pwd-carr (.toCharArray pwd)
        cred     (mcr/create usr adb pwd-carr)
        host     host]
    (mg/connect-with-credentials host cred)))

(mount/defstate db-conn
  :start (get-conn)
  :stop (mg/disconnect db-conn))

(defn file->problems [f]
  (let [read-data (->> f slurp read-string)
        mongodb-format (mapv #(clojure.set/rename-keys % {:id :_id}) read-data)]
    mongodb-format))

(defn seed-problems
  "Seed problems from a file"
  [conn data]
  (let [db      (mg/get-db conn "progenDojo")
        db-coll "problems"
        res     (mc/insert-batch db db-coll data)]
    (acknowledged? res)))

(defn get-all-problems
  "Get problems"
  [conn]
  (let [db  (mg/get-db conn "progenDojo")
        res (mc/find-maps db "problems")]
    (vec res)))

(defn remove-problems
  "Get problems"
  [conn]
  (let [db  (mg/get-db conn "progenDojo")
        res (mc/remove db "problems")]
    res))

(defn get-problem-by-id [conn id]
  (let [db  (mg/get-db conn "progenDojo")
        res (mc/find-maps db "problems" {:_id id})]
    (vec res)))

(comment
  (mg/get-db db-conn "progenDojo")

  (mu/random-uuid)
  
  (seed-problems db-conn (vec (take 10 (file->problems "resources/initial-problems.edn"))))
  (seed-problems db-conn (file->problems "resources/initial-problems.edn"))
  (type (get-all-problems db-conn))
  (remove-problems db-conn)

  (type (get-problem-by-id db-conn 1))
  
  (mc/insert-batch db "documents" [{ :first_name "John" :last_name "Lennon" }
                                   { :first_name "Paul" :last_name "McCartney"}])
  
  (let [conn db-conn
        db   (mg/get-db conn "progenDojo")
        res  (mc/insert db "documents-test" {:_id        (mu/random-uuid)
                                             :first_name "John"
                                             :last_name  "Lennon" })]
    (acknowledged? res))

  (let [conn db-conn
        db   (mg/get-db conn "progenDojo")
        coll "problems"]
    (mc/find-maps db coll {:_id 1}))
  
  )

