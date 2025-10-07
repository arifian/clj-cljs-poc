(ns frontend.shadow
  (:require [mount.core :as mount]
            [wrench.core :as cfg]))

(cfg/def active?
  {:name    :frontend/active?
   :spec    boolean?
   :default false})

(defmacro jit [sym]
  `(requiring-resolve '~sym))

(defn start-shadow-cljs
  "Starting shadow watch"
  ([]
   (start-shadow-cljs :my-build))
  ([build-id]
   (when (nil? @@(jit shadow.cljs.devtools.server.runtime/instance-ref))
     ((jit shadow.cljs.devtools.server/start!))
     ((jit shadow.cljs.devtools.api/watch) build-id)
     (loop []
       (when (nil? @@(jit shadow.cljs.devtools.server.runtime/instance-ref))
         (Thread/sleep 250)
         (recur))))))

(defn stop-shadow-cljs
  "Stopping shadow watch"
  ([]
   (stop-shadow-cljs :my-build))
  ([build-id]
   ((jit shadow.cljs.devtools.server/stop!))))

(defn cljs-repl-connect [build-id]
  ;; (println "To exit to cljs invoke :cljs/quit \n")
  ((jit shadow.cljs.devtools.api/nrepl-select) build-id))

(defn cljs-repl-start
  "Startig as repl form"
  ([]
   (cljs-repl-start :my-build))
  ([build-id]
   (start-shadow-cljs build-id)
   (cljs-repl-connect build-id)))

(defn cljs-repl-stop
  "Placeholder, doesnt work after repl start since stop function invoked under cljs namespace"
  ([]
   (cljs-repl-stop :my-build))
  ([build-id]
   (stop-shadow-cljs build-id)))

(defn browse "Opens Browser" []
  ((jit clojure.java.browse/browse-url)
   "http://localhost:8000"))

(mount/defstate shadow-cljs
  :start (start-shadow-cljs)
  :stop (stop-shadow-cljs))

(comment
  (frontend.shadow/cljs-repl-connect :my-build)
  )
