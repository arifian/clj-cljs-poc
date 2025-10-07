(ns user
  ;; (:gen-class)
  (:require [clojure.tools.namespace.repl :as ns-tools :refer [refresh]]
            [server.server :as server]
            [config :as config]
            [db.mongo :as mongo]
            [frontend.shadow :as shadow]
            [mount.core :as mount]))

;; (shadow/start-shadow-cljs) (shadow/stop-shadow-cljs)

(ns-tools/set-refresh-dirs "src/clj" "src/dev")

(def default-mounts [#'server/http-server-mount
                     #'mongo/db-conn])

(defn sys-mounts []
  (if shadow/active?
    (conj default-mounts #'shadow/shadow-cljs)
    default-mounts))

(defn start []
  (mount/start #'config/http-config)
  (if (mount/start (sys-mounts)) :ready :failed)
  ;; (cfg/reset! :env (cfg/from-file "dev/config.edn"))
  ;; (if-not (cfg/validate-and-print)
  ;;   (log/error "Unable to start, because config is not correct")
  ;;   (do (mount/start start-components)
  ;;       (mount/start reset-components)))
  )

(defn stop []
  (mount/stop #'config/http-config)
  (mount/stop (sys-mounts))
  :stopped)

(defn reset []
  (stop)
  (ns-tools/refresh :after 'user/start))

(defn mount-state [] (map deref (sys-mounts)))

(defn -main
  "The entry-point"
  [& args]
  (println "\nCreating your server...")
  (start))

(comment
  (mount-state)
  (deref #'config/http-config)
  (shadow/cljs-repl-connect :my-build)
  :cljs/quit
  )
